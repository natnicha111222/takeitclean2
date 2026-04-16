import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, DeviceHistory } from '../../shared/models';

@Injectable({ providedIn: 'root' })
export class HistoryService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getHistory(deviceId: number, range: string): Observable<ApiResponse<DeviceHistory>> {
    return this.http.get<ApiResponse<DeviceHistory>>(
      `${this.apiUrl}/devices/${deviceId}/history?range=${range}`
    );
  }
}
