import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  template: `
    <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
      <div class="bg-white rounded-2xl shadow p-8 w-full max-w-sm">
        <h2 class="text-xl font-bold mb-6 text-center">ลืมรหัสผ่าน</h2>
        <form [formGroup]="form" (ngSubmit)="onSubmit()">
          <input formControlName="email" type="email" placeholder="อีเมลของคุณ"
            class="w-full px-4 py-2 border rounded-lg mb-4 focus:outline-none focus:ring-2 focus:ring-blue-500">
          @if (message) { <p class="text-green-600 text-sm mb-4">{{ message }}</p> }
          <button type="submit" class="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700">
            ส่ง Link รีเซ็ต
          </button>
        </form>
        <div class="text-center mt-4">
          <a routerLink="/login" class="text-sm text-blue-600 hover:underline">กลับไปหน้า Login</a>
        </div>
      </div>
    </div>
  `
})
export class ForgotPasswordComponent {
  form: FormGroup;
  message = '';

  constructor(private fb: FormBuilder, private authService: AuthService) {
    this.form = this.fb.group({ email: ['', [Validators.required, Validators.email]] });
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    this.authService.forgotPassword(this.form.value.email).subscribe({
      next: () => this.message = 'ส่ง link ไปยัง email แล้ว',
      error: () => this.message = 'เกิดข้อผิดพลาด กรุณาลองใหม่'
    });
  }
}
