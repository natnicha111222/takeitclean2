import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../../shared/models';

export interface AppInfo {
  appName: string;
  version: string;
  deviceCount: number;
  developer: string;
  lastUpdated: string;
}

@Injectable({ providedIn: 'root' })
export class SettingsService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  setAlias(deviceId: number, aliasName: string): Observable<ApiResponse<null>> {
    return this.http.put<ApiResponse<null>>(`${this.apiUrl}/settings/devices/${deviceId}/alias`, { aliasName });
  }

  addDevice(ipAddress: string): Observable<ApiResponse<null>> {
    return this.http.post<ApiResponse<null>>(`${this.apiUrl}/settings/devices`, { ipAddress });
  }

  removeDevice(deviceId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/settings/devices/${deviceId}`);
  }

  getAppInfo(): Observable<ApiResponse<AppInfo>> {
    return this.http.get<ApiResponse<AppInfo>>(`${this.apiUrl}/settings/app-info`);
  }

  changePassword(currentPassword: string, newPassword: string): Observable<ApiResponse<null>> {
    return this.http.put<ApiResponse<null>>(`${this.apiUrl}/auth/password`, { currentPassword, newPassword });
  }
}
