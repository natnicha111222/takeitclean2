import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Device } from '../../../shared/models';

@Component({
  selector: 'app-device-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './device-card.component.html',
})
export class DeviceCardComponent {
  @Input() device!: Device;
  @Output() callTechnician = new EventEmitter<Device>();

  get cardStyle(): string {
    if (this.device.status === 'OFFLINE') return 'background: white; border: 1px solid #e5e7eb';
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'background: white; border-left: 3px solid #185fa5';
      case 'MODERATE': return 'background: white; border-left: 3px solid #ba7517';
      case 'POOR': return 'background: white; border-left: 3px solid #a32d2d';
      default: return 'background: white; border: 1px solid #e5e7eb';
    }
  }

  get badgeStyle(): string {
    if (this.device.status === 'OFFLINE') return 'background: #f3f4f6; color: #9ca3af';
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'background: #dbeafe; color: #0c447c';
      case 'MODERATE': return 'background: #fef3c7; color: #633806';
      case 'POOR': return 'background: #fee2e2; color: #791f1f';
      default: return 'background: #f3f4f6; color: #9ca3af';
    }
  }

  get percentStyle(): string {
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'color: #185fa5';
      case 'MODERATE': return 'color: #ba7517';
      case 'POOR': return 'color: #a32d2d';
      default: return 'color: #9ca3af';
    }
  }

  get barStyle(): string {
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'background: #185fa5';
      case 'MODERATE': return 'background: #ba7517';
      case 'POOR': return 'background: #a32d2d';
      default: return 'background: #d1d5db';
    }
  }

  get qualityColor(): string {
    if (this.device.status === 'OFFLINE') return 'bg-gray-100 border-gray-300';
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'bg-green-50 border-green-300';
      case 'MODERATE': return 'bg-yellow-50 border-yellow-300';
      case 'POOR': return 'bg-red-50 border-red-300';
      default: return 'bg-gray-100 border-gray-300';
    }
  }

  get qualityBadgeColor(): string {
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'bg-green-100 text-green-700';
      case 'MODERATE': return 'bg-yellow-100 text-yellow-700';
      case 'POOR': return 'bg-red-100 text-red-700';
      default: return 'bg-gray-100 text-gray-500';
    }
  }

  get qualityLabel(): string {
    switch (this.device.qualityLevel) {
      case 'EXCELLENT': return 'ดีเยี่ยม';
      case 'MODERATE': return 'ปานกลาง';
      case 'POOR': return 'แย่';
      default: return 'ออฟไลน์';
    }
  }

  get showCallButton(): boolean {
    return (this.device.qualityLevel === 'POOR' || this.device.status === 'BROKEN')
      && this.device.status !== 'WAITING_TECH'
      && this.device.status !== 'TECH_COMING';
  }

  get deviceName(): string {
    return this.device.aliasName || this.device.ipAddress;
  }
}
