import { ChangeDetectorRef,Component,OnInit,inject } from '@angular/core';
import { NgFor } from '@angular/common';
import { ApiService,ServiceItem,Incident } from './api.service';
@Component({standalone:true,imports:[NgFor],template:`<h1>Operations dashboard</h1><section class="cards"><article class="card">Monitored<strong>{{services.length}}</strong></article><article class="card">Healthy<strong>{{count('HEALTHY')}}</strong></article><article class="card">Degraded<strong>{{count('DEGRADED')}}</strong></article><article class="card">Down<strong>{{count('DOWN')}}</strong></article><article class="card">Active incidents<strong>{{activeIncidents}}</strong></article></section><h2>Recent incidents</h2><div class="table-wrap"><table><thead><tr><th>Service</th><th>Title</th><th>Severity</th><th>Status</th></tr></thead><tbody><tr *ngFor="let incident of incidents"><td>{{incident.serviceName}}</td><td>{{incident.title}}</td><td>{{incident.severity}}</td><td>{{incident.status}}</td></tr></tbody></table></div>`})
export class DashboardComponent implements OnInit {
  private api=inject(ApiService); private cdr=inject(ChangeDetectorRef); services:ServiceItem[]=[]; incidents:Incident[]=[];
  ngOnInit(){
    this.api.services().subscribe(v=>{this.services=v;this.cdr.markForCheck();});
    this.api.incidents().subscribe(v=>{this.incidents=v;this.cdr.markForCheck();});
  }
  count(status:string){return this.services.filter(s=>s.status===status).length;}
  get activeIncidents(){return this.incidents.filter(i=>i.status!=='RESOLVED').length;}
}
