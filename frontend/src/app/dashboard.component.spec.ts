import { ComponentFixture,TestBed } from '@angular/core/testing';
import { HttpTestingController,provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { DashboardComponent } from './dashboard.component';

describe('DashboardComponent',()=>{
  let fixture:ComponentFixture<DashboardComponent>;
  let http:HttpTestingController;

  beforeEach(async()=>{
    await TestBed.configureTestingModule({
      imports:[DashboardComponent],
      providers:[provideHttpClient(),provideHttpClientTesting()]
    }).compileComponents();
    fixture=TestBed.createComponent(DashboardComponent);
    http=TestBed.inject(HttpTestingController);
  });

  afterEach(()=>http.verify());

  it('renders service and active incident totals from the API',async()=>{
    fixture.detectChanges();
    http.expectOne('/api/v1/services').flush([
      {id:1,name:'Billing',status:'HEALTHY'},
      {id:2,name:'Search',status:'DOWN'}
    ]);
    http.expectOne('/api/v1/incidents').flush([
      {id:7,serviceId:2,serviceName:'Search',title:'Unavailable',severity:'HIGH',status:'OPEN'}
    ]);
    expect(fixture.componentInstance.services.length).toBe(2);
    expect(fixture.componentInstance.incidents.length).toBe(1);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Monitored2');
    expect(fixture.nativeElement.textContent).toContain('Healthy1');
    expect(fixture.nativeElement.textContent).toContain('Down1');
    expect(fixture.nativeElement.textContent).toContain('Active incidents1');
    expect(fixture.nativeElement.textContent).toContain('Unavailable');
  });
});
