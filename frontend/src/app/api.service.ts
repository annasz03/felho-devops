import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ServiceItem {id:number;name:string;description:string;endpointUrl:string;monitoringIntervalMs:number;failureThreshold:number;status:string;createdAt:string;lastHeartbeatAt:string|null;lastSuccessAt:string|null;apiKey?:string}
export interface Incident {id:number;serviceId:number;serviceName:string;title:string;description:string;severity:string;status:string;openedAt:string}

@Injectable({providedIn:'root'})
export class ApiService {
  private http=inject(HttpClient);
  readonly base='/api/v1';
  register(value:{displayName:string;email:string;password:string}):Observable<{token:string}>{return this.http.post<{token:string}>(`${this.base}/auth/register`,value);}
  login(value:{email:string;password:string}):Observable<{token:string}>{return this.http.post<{token:string}>(`${this.base}/auth/login`,value);}
  services():Observable<ServiceItem[]>{return this.http.get<ServiceItem[]>(`${this.base}/services`);}
  createService(value:Partial<ServiceItem>):Observable<ServiceItem>{return this.http.post<ServiceItem>(`${this.base}/services`,value);}
  incidents():Observable<Incident[]>{return this.http.get<Incident[]>(`${this.base}/incidents`);}
  updateIncident(id:number,status:string):Observable<Incident>{return this.http.patch<Incident>(`${this.base}/incidents/${id}/status?status=${status}`,{});}
}
