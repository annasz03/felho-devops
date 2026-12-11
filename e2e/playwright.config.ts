import { defineConfig } from '@playwright/test';
const ci=Boolean(process.env.CI);
export default defineConfig({
  testDir:'./tests',timeout:90000,use:{baseURL:process.env.BASE_URL||'http://localhost:4200',trace:'retain-on-failure'},
  webServer:ci?undefined:{command:'docker compose -f docker-compose.yml -f docker-compose.e2e.yml up --build -d',url:'http://localhost:4200',timeout:180000,reuseExistingServer:true}
});
