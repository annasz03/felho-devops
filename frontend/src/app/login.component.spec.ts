import { ComponentFixture,TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { LoginComponent } from './login.component';

describe('LoginComponent',()=>{
 let fixture:ComponentFixture<LoginComponent>;
 beforeEach(async()=>{await TestBed.configureTestingModule({imports:[LoginComponent],providers:[provideHttpClient(),provideHttpClientTesting(),provideRouter([])]}).compileComponents();fixture=TestBed.createComponent(LoginComponent);fixture.detectChanges();});
 it('starts with an invalid form',()=>expect(fixture.componentInstance.form.valid).toBeFalse());
 it('validates email and password',()=>{fixture.componentInstance.form.setValue({email:'bad','password':'short'});expect(fixture.componentInstance.form.invalid).toBeTrue();});
});
