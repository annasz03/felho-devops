import { Component } from '@angular/core';
import { RouterLink,RouterOutlet } from '@angular/router';
@Component({standalone:true,selector:'app-root',imports:[RouterOutlet,RouterLink],template:`<div class="shell"><aside class="sidebar"><h2>ServiceOps</h2><nav><a routerLink="/">Dashboard</a><a routerLink="/services">Services</a><a routerLink="/incidents">Incidents</a><a routerLink="/settings">Settings</a></nav></aside><main class="main"><router-outlet/></main></div>`})
export class AppComponent {}
