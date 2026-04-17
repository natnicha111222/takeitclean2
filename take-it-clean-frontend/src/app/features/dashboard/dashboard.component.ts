import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DeviceService } from './device.service';
import { DeviceCardComponent } from './device-card/device-card.component';
import { Device } from '../../shared/models';
import { AuthService } from '../auth/auth.service';
import { TicketService } from '../technician/ticket.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, DeviceCardComponent],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent implements OnInit, OnDestroy {
  devices: Device[] = [];
  username = '';
  today = new Date().toLocaleDateString('th-TH', { year: 'numeric', month: 'long', day: 'numeric' });
  showCallDialog = false;
  selectedDevice?: Device;
  callDescription = '';
  isSubmitting = false;
  private sub?: Subscription;

  constructor(
    private deviceService: DeviceService,
    private authService: AuthService,
    private ticketService: TicketService
  ) {}

  ngOnInit(): void {
    this.username = this.authService.getUsername() || '';
    this.deviceService.startPolling();
    this.sub = this.deviceService.devices$.subscribe(d => this.devices = d);
  }

  ngOnDestroy(): void {
    this.deviceService.stopPolling();
    this.sub?.unsubscribe();
  }

  onCallTechnician(device: Device): void {
    this.selectedDevice = device;
    this.callDescription = `คุณภาพแอร์ต่ำ (${device.qualityPercent?.toFixed(0)}%) ต้องตรวจสอบ`;
    this.showCallDialog = true;
  }

  confirmCall(): void {
    if (!this.selectedDevice || this.isSubmitting) return;
    this.isSubmitting = true;
    this.ticketService.createTicket({ deviceId: this.selectedDevice.id, description: this.callDescription }).subscribe({
      next: (res) => {
        this.isSubmitting = false;
        this.showCallDialog = false;
        if (res.success) this.deviceService.loadDevices();
      },
      error: (err) => {
        this.isSubmitting = false;
        this.showCallDialog = false;
        alert(err.error?.message || 'เกิดข้อผิดพลาด');
      }
    });
  }

  get onlineCount(): number { return this.devices.filter(d => d.status === 'ONLINE').length; }
  get offlineCount(): number { return this.devices.filter(d => d.status === 'OFFLINE').length; }
}
