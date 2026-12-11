import { Component,inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ReactiveFormsModule,FormBuilder,Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from './api.service';
@Component({standalone:true,imports:[ReactiveFormsModule,NgIf],template:`<form class="auth" [formGroup]="form" (ngSubmit)="submit()"><h1>Create account</h1><input formControlName="displayName" placeholder="Display name"><input type="email" formControlName="email" placeholder="Email"><input type="password" formControlName="password" placeholder="Password (8+ characters)"><button [disabled]="form.invalid">Register</button><p *ngIf="error" role="alert">{{error}}</p></form>`})
export class RegisterComponent {
  private fb=inject(FormBuilder); private api=inject(ApiService); private router=inject(Router);
  form=this.fb.nonNullable.group({displayName:['',[Validators.required,Validators.maxLength(120)]],email:['',[Validators.required,Validators.email]],password:['',[Validators.required,Validators.minLength(8),Validators.maxLength(72)]]});
  error='';
  submit(){
    this.error='';
    if(this.form.valid)this.api.register(this.form.getRawValue()).subscribe({
      next:r=>{sessionStorage.setItem('serviceops_token',r.token);this.router.navigate(['/']);},
      error:()=>this.error='Could not create the account. Check the details or try another email.'
    });
  }
}
