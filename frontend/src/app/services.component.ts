import { Component,OnInit,inject } from '@angular/core';
import { ReactiveFormsModule,FormBuilder,Validators } from '@angular/forms';
import { NgFor,NgClass } from '@angular/common';
import { ApiService,ServiceItem } from './api.service';
@Component({standalone:true,imports:[ReactiveFormsModule,NgFor,NgClass],template:`<h1>Monitored services</h1><form [formGroup]="form" (ngSubmit)="create()"><input formControlName="name" placeholder="Service name"><input formControlName="endpointUrl" placeholder="https://api.example.com/health"><input type="number" formControlName="monitoringIntervalMs" placeholder="Interval ms"><input type="number" formControlName="failureThreshold" placeholder="Failure threshold"><button [disabled]="form.invalid">Add service</button></form><div class="table-wrap"><table><thead><tr><th>Name</th><th>Endpoint</th><th>Status</th><th>API key</th></tr></thead><tbody><tr *ngFor="let s of services"><td>{{s.name}}</td><td>{{s.endpointUrl}}</td><td><span class="status" [ngClass]="s.status.toLowerCase()">{{s.status}}</span></td><td>{{s.apiKey||'Hidden'}}</td></tr></tbody></table></div>`})
export class ServicesComponent implements OnInit {
  private api=inject(ApiService);private fb=inject(FormBuilder); services:ServiceItem[]=[];
  form=this.fb.nonNullable.group({name:['',[Validators.required]],endpointUrl:['',[Validators.required]],monitoringIntervalMs:[30000,[Validators.min(1000)]],failureThreshold:[2,[Validators.min(1),Validators.max(10)]],description:['']});
  ngOnInit(){this.load();}
  load(){this.api.services().subscribe(v=>this.services=v);}
  create(){if(this.form.valid)this.api.createService(this.form.getRawValue()).subscribe(s=>{this.services=[...this.services,s];this.form.reset({name:'',endpointUrl:'',monitoringIntervalMs:30000,failureThreshold:2,description:''});});}
}
