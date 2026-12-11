import { Component } from '@angular/core';
@Component({standalone:true,template:`<h1>User settings</h1><section class="card"><h2>Session</h2><p>JWT authentication is enabled.</p><button (click)="logout()">Sign out</button></section>`})
export class SettingsComponent { logout(){sessionStorage.removeItem('serviceops_token');location.href='/login';} }
