import { TestBed } from '@angular/core/testing';
import { HttpClient,provideHttpClient,withInterceptors } from '@angular/common/http';
import { HttpTestingController,provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor',()=>{
  let http:HttpTestingController;
  beforeEach(()=>{sessionStorage.clear();TestBed.configureTestingModule({providers:[provideHttpClient(withInterceptors([authInterceptor])),provideHttpClientTesting()]});http=TestBed.inject(HttpTestingController);});
  afterEach(()=>http.verify());

  it('adds the stored bearer token',()=>{
    sessionStorage.setItem('serviceops_token','test-token');
    TestBed.inject(HttpClient).get('/api/v1/services').subscribe();
    const request=http.expectOne('/api/v1/services');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush([]);
  });
});
