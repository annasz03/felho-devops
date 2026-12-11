import { test,expect } from '@playwright/test';

test('register, login and create service',async({page,request})=>{
  const email=`e2e-${Date.now()}@example.com`;
  await page.goto('/register');
  await page.getByPlaceholder('Display name').fill('E2E User');
  await page.getByPlaceholder('Email').fill(email);
  await page.getByPlaceholder('Password (8+ characters)').fill('password123');
  const registrationResponse=page.waitForResponse(response=>response.url().includes('/api/v1/auth/register'));
  await page.getByRole('button',{name:'Register'}).click();
  expect((await registrationResponse).status()).toBe(200);
  await expect(page).toHaveURL('/');
  await page.goto('/services');
  await page.getByPlaceholder('Service name').fill('Demo API');
  await page.getByPlaceholder('https://api.example.com/health').fill('https://api.example.com/health');
  await page.getByRole('button',{name:'Add service'}).click();
  await expect(page.getByText('Demo API')).toBeVisible();
});

test('unauthorized heartbeat is rejected and valid heartbeat succeeds',async({request})=>{
  const email=`api-${Date.now()}@example.com`;
  const password='password123';
  await request.post('/api/v1/auth/register',{data:{displayName:'API User',email,password}});
  const login=await request.post('/api/v1/auth/login',{data:{email,password}});
  const {token}=await login.json();
  const created=await request.post('/api/v1/services',{headers:{Authorization:`Bearer ${token}`},data:{name:'Heartbeat API',endpointUrl:'http://example.com',monitoringIntervalMs:1000,failureThreshold:2}});
  expect(created.status()).toBe(201);
  const service=await created.json();
  const denied=await request.post(`/api/v1/heartbeats/${service.id}`,{headers:{'X-Service-API-Key':'wrong'},data:{status:'UP',responseTimeMs:20}});
  expect([401,403]).toContain(denied.status());
  const allowed=await request.post(`/api/v1/heartbeats/${service.id}`,{headers:{'X-Service-API-Key':service.apiKey},data:{status:'UP',responseTimeMs:20}});
  expect(allowed.status()).toBe(202);
});

test('missed heartbeats open an incident and a healthy heartbeat resolves it',async({request})=>{
  const email=`recovery-${Date.now()}@example.com`;
  const password='password123';
  await request.post('/api/v1/auth/register',{data:{displayName:'Recovery User',email,password}});
  const login=await request.post('/api/v1/auth/login',{data:{email,password}});
  const {token}=await login.json();
  const headers={Authorization:`Bearer ${token}`};
  const created=await request.post('/api/v1/services',{headers,data:{
    name:'Recovery API',endpointUrl:'http://example.com',monitoringIntervalMs:1000,failureThreshold:1
  }});
  expect(created.status()).toBe(201);
  const service=await created.json();

  await expect.poll(async()=>{
    const response=await request.get('/api/v1/incidents',{headers});
    const incidents=await response.json();
    return incidents.some((incident:{serviceId:number;status:string})=>
      incident.serviceId===service.id && incident.status==='OPEN');
  },{timeout:15000,intervals:[250,500,1000,1500]}).toBe(true);

  const heartbeat=await request.post(`/api/v1/heartbeats/${service.id}`,{
    headers:{'X-Service-API-Key':service.apiKey},
    data:{status:'UP',responseTimeMs:18}
  });
  expect(heartbeat.status()).toBe(202);

  await expect.poll(async()=>{
    const response=await request.get('/api/v1/incidents',{headers});
    const incidents=await response.json();
    return incidents.find((incident:{serviceId:number})=>incident.serviceId===service.id)?.status;
  },{timeout:5000,intervals:[250,500,1000]}).toBe('RESOLVED');
});
