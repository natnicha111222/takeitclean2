import { Injectable, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, interval, Subscription, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, Device } from '../../shared/models';

@Injectable({ providedIn: 'root' })
export class DeviceService implements OnDestroy {
  private apiUrl = environment.apiUrl;
  private devicesSubject = new BehaviorSubject<Device[]>([]);
  devices$ = this.devicesSubject.asObservable();
  private pollingSub?: Subscription;

  constructor(private http: HttpClient) {}

  getDevices() {
    return this.http.get<ApiResponse<Device[]>>(`${this.apiUrl}/devices`);
  }

  startPolling(): void {
    this.stopPolling();
    this.loadDevices();
    this.pollingSub = interval(5000).pipe(
      switchMap(() => this.getDevices())
    ).subscribe(res => {
      if (res.success && res.data) this.devicesSubject.next(res.data);
    });
  }

  stopPolling(): void {
    this.pollingSub?.unsubscribe();
  }

  loadDevices(): void {
    this.getDevices().subscribe(res => {
      if (res.success && res.data) this.devicesSubject.next(res.data);
    });
  }

  ngOnDestroy(): void { this.stopPolling(); }
}
