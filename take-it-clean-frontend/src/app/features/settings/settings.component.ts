import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SettingsService, AppInfo } from './settings.service';
import { DeviceService } from '../dashboard/device.service';
import { AuthService } from '../auth/auth.service';
import { Device } from '../../shared/models';
import { Router } from '@angular/router';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, ReactiveFormsModule],
  templateUrl: './settings.component.html',
})
export class SettingsComponent implements OnInit {
  devices: Device[] = [];
  appInfo?: AppInfo;
  editingDeviceId?: number;
  editingAlias = '';
  showAddDevice = false;
  newIpAddress = '';
  passwordForm: FormGroup;
  passwordMessage = '';

  constructor(
    private settingsService: SettingsService,
    private deviceService: DeviceService,
    private authService: AuthService,
    private router: Router,
    private fb: FormBuilder
  ) {
    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
    });
  }

  ngOnInit(): void {
    this.loadDevices();
    this.loadAppInfo();
  }

  loadDevices(): void {
    this.deviceService.getDevices().subscribe(res => {
      if (res.success && res.data) this.devices = res.data;
    });
  }

  loadAppInfo(): void {
    this.settingsService.getAppInfo().subscribe(res => {
      if (res.success && res.data) this.appInfo = res.data;
    });
  }

  startEdit(device: Device): void {
    this.editingDeviceId = device.id;
    this.editingAlias = device.aliasName || '';
  }

  saveAlias(deviceId: number): void {
    this.settingsService.setAlias(deviceId, this.editingAlias).subscribe({
      next: () => { this.editingDeviceId = undefined; this.loadDevices(); }
    });
  }

  addDevice(): void {
    if (!this.newIpAddress) return;
    this.settingsService.addDevice(this.newIpAddress).subscribe({
      next: () => { this.showAddDevice = false; this.newIpAddress = ''; this.loadDevices(); }
    });
  }

  showDeleteDialog = false;
  deletingDeviceId?: number;
  deletingDeviceName = '';

  confirmRemoveDevice(deviceId: number, deviceName: string): void {
    this.deletingDeviceId = deviceId;
    this.deletingDeviceName = deviceName;
    this.showDeleteDialog = true;
  }

  removeDevice(deviceId: number): void {
    this.showDeleteDialog = false;
    this.settingsService.removeDevice(deviceId).subscribe({
      next: () => this.loadDevices()
    });
  }

  changePassword(): void {
    if (this.passwordForm.invalid) return;
    const { currentPassword, newPassword } = this.passwordForm.value;
    this.settingsService.changePassword(currentPassword, newPassword).subscribe({
      next: () => {
        this.passwordMessage = 'เปลี่ยนรหัสผ่านสำเร็จ';
        this.passwordForm.reset();
      },
      error: (err) => {
        this.passwordMessage = err.error?.message || 'รหัสผ่านเดิมไม่ถูกต้อง';
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
