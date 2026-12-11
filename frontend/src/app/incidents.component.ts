import { ChangeDetectorRef,Component,OnInit,inject } from '@angular/core';
import { NgFor,NgIf } from '@angular/common';
import { ApiService,Incident } from './api.service';
@Component({standalone:true,imports:[NgFor,NgIf],template:`<h1>Incidents</h1><div class="table-wrap"><table><thead><tr><th>Service</th><th>Incident</th><th>Status</th><th>Action</th></tr></thead><tbody><tr *ngFor="let i of incidents"><td>{{i.serviceName}}</td><td>{{i.title}}</td><td>{{i.status}}</td><td><button *ngIf="i.status==='OPEN'" (click)="ack(i)">Acknowledge</button></td></tr></tbody></table></div>`})
export class IncidentsComponent implements OnInit {
  private api=inject(ApiService); private cdr=inject(ChangeDetectorRef); incidents:Incident[]=[];
  ngOnInit(){this.load();}
  load(){this.api.incidents().subscribe(v=>{this.incidents=v;this.cdr.markForCheck();});}
  ack(i:Incident){this.api.updateIncident(i.id,'ACKNOWLEDGED').subscribe(()=>this.load());}
}
