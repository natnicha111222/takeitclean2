import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HistoryService } from './history.service';
import { DeviceService } from '../dashboard/device.service';
import { Device, DeviceHistory, HistoryReading } from '../../shared/models';
import { NgChartsModule } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, NgChartsModule],
  templateUrl: './history.component.html',
})
export class HistoryComponent implements OnInit {
  devices: Device[] = [];
  selectedDeviceId?: number;
  selectedRange = '1h';
  ranges = ['1h', '6h', '1d', '1w'];
  rangeLabels: Record<string, string> = { '1h': '1 ชม.', '6h': '6 ชม.', '1d': '1 วัน', '1w': '1 สัปดาห์' };
  history?: DeviceHistory;
  isLoading = false;

  chartData: ChartConfiguration<'bar'>['data'] = { labels: [], datasets: [{ data: [], label: 'คุณภาพ (%)' }] };
  chartOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    scales: { y: { min: 0, max: 100 } }
  };

  constructor(private historyService: HistoryService, private deviceService: DeviceService) {}

  ngOnInit(): void {
    this.deviceService.getDevices().subscribe(res => {
      if (res.success && res.data) {
        this.devices = res.data;
        if (this.devices.length > 0) {
          this.selectedDeviceId = this.devices[0].id;
          this.loadHistory();
        }
      }
    });
  }

  loadHistory(): void {
    if (!this.selectedDeviceId) return;
    this.isLoading = true;
    this.historyService.getHistory(this.selectedDeviceId, this.selectedRange).subscribe({
      next: res => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.history = res.data;
          this.updateChart(res.data.readings);
        }
      },
      error: () => this.isLoading = false
    });
  }

  updateChart(readings: HistoryReading[]): void {
    const reversed = [...readings].reverse();
    this.chartData = {
      labels: reversed.map(r => new Date(r.recordedAt).toLocaleTimeString('th-TH', { hour: '2-digit', minute: '2-digit' })),
      datasets: [{
        data: reversed.map(r => r.qualityPercent),
        label: 'คุณภาพ (%)',
        backgroundColor: reversed.map(r =>
          r.qualityLevel === 'EXCELLENT' ? '#22c55e' :
          r.qualityLevel === 'MODERATE' ? '#eab308' : '#ef4444'
        )
      }]
    };
  }

  getDeviceName(device: Device): string {
    return device.aliasName || device.ipAddress;
  }

  getQualityLabel(level: string): string {
    return level === 'EXCELLENT' ? 'ดี' : level === 'MODERATE' ? 'ปานกลาง' : 'แย่';
  }

  getQualityClass(level: string): string {
    return level === 'EXCELLENT' ? 'text-green-600' : level === 'MODERATE' ? 'text-yellow-600' : 'text-red-600';
  }

  getQualityStyle(level: string): string {
    if (level === 'EXCELLENT') return 'color: #185fa5';
    if (level === 'MODERATE') return 'color: #ba7517';
    return 'color: #a32d2d';
  }
}
