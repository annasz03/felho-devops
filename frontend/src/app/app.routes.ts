import { Routes } from '@angular/router';
import { authGuard } from './auth.guard';
export const routes:Routes=[
  {path:'login',loadComponent:()=>import('./login.component').then(m=>m.LoginComponent)},
  {path:'register',loadComponent:()=>import('./register.component').then(m=>m.RegisterComponent)},
  {path:'',canActivate:[authGuard],loadComponent:()=>import('./dashboard.component').then(m=>m.DashboardComponent)},
  {path:'services',canActivate:[authGuard],loadComponent:()=>import('./services.component').then(m=>m.ServicesComponent)},
  {path:'incidents',canActivate:[authGuard],loadComponent:()=>import('./incidents.component').then(m=>m.IncidentsComponent)},
  {path:'settings',canActivate:[authGuard],loadComponent:()=>import('./settings.component').then(m=>m.SettingsComponent)}
];
