import { Component,inject } from '@angular/core';
import { ReactiveFormsModule,FormBuilder,Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from './api.service';
import { NgIf } from '@angular/common';
@Component({standalone:true,imports:[ReactiveFormsModule,NgIf],template:`<form class="auth" [formGroup]="form" (ngSubmit)="submit()"><h1>Sign in</h1><input aria-label="Email" type="email" formControlName="email" placeholder="Email"><input aria-label="Password" type="password" formControlName="password" placeholder="Password"><button [disabled]="form.invalid">Sign in</button><p *ngIf="error">{{error}}</p><a href="/register">Create account</a></form>`})
export class LoginComponent {
  private fb=inject(FormBuilder); private api=inject(ApiService); private router=inject(Router);
  form=this.fb.nonNullable.group({email:['',[Validators.required,Validators.email]],password:['',[Validators.required,Validators.minLength(8)]]});
  error='';
  submit(){if(this.form.valid)this.api.login(this.form.getRawValue()).subscribe({next:r=>{sessionStorage.setItem('serviceops_token',r.token);this.router.navigate(['/']);},error:()=>this.error='Invalid email or password'});}
}
