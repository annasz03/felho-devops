import { ComponentFixture,TestBed } from '@angular/core/testing';
import { HttpTestingController,provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { IncidentsComponent } from './incidents.component';

describe('IncidentsComponent',()=>{
  let fixture:ComponentFixture<IncidentsComponent>;
  let http:HttpTestingController;

  beforeEach(async()=>{
    await TestBed.configureTestingModule({
      imports:[IncidentsComponent],
      providers:[provideHttpClient(),provideHttpClientTesting()]
    }).compileComponents();
    fixture=TestBed.createComponent(IncidentsComponent);
    http=TestBed.inject(HttpTestingController);
  });

  afterEach(()=>http.verify());

  it('acknowledges an open incident and refreshes the status',async()=>{
    fixture.detectChanges();
    const list=http.expectOne('/api/v1/incidents');
    list.flush([{id:4,serviceId:2,serviceName:'Search',title:'Unavailable',severity:'HIGH',status:'OPEN'}]);
    expect(fixture.componentInstance.incidents.length).toBe(1);
    await fixture.whenStable();
    fixture.detectChanges();

    fixture.nativeElement.querySelector('button').click();
    http.expectOne('/api/v1/incidents/4/status?status=ACKNOWLEDGED').flush({
      id:4,serviceId:2,serviceName:'Search',title:'Unavailable',severity:'HIGH',status:'ACKNOWLEDGED'
    });
    http.expectOne('/api/v1/incidents').flush([
      {id:4,serviceId:2,serviceName:'Search',title:'Unavailable',severity:'HIGH',status:'ACKNOWLEDGED'}
    ]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('ACKNOWLEDGED');
  });
});
