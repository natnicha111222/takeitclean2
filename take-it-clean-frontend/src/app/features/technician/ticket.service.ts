import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, ServiceTicket, CreateTicketRequest, TicketStatus } from '../../shared/models';

@Injectable({ providedIn: 'root' })
export class TicketService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getTickets(status?: TicketStatus): Observable<ApiResponse<ServiceTicket[]>> {
    const params = status ? `?status=${status}` : '';
    return this.http.get<ApiResponse<ServiceTicket[]>>(`${this.apiUrl}/tickets${params}`);
  }

  createTicket(request: CreateTicketRequest): Observable<ApiResponse<ServiceTicket>> {
    return this.http.post<ApiResponse<ServiceTicket>>(`${this.apiUrl}/tickets`, request);
  }

  updateStatus(ticketId: number, status: TicketStatus): Observable<ApiResponse<ServiceTicket>> {
    return this.http.put<ApiResponse<ServiceTicket>>(`${this.apiUrl}/tickets/${ticketId}/status`, { status });
  }

  cancelTicket(ticketId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/tickets/${ticketId}`);
  }

  updateDescription(ticketId: number, description: string): Observable<ApiResponse<ServiceTicket>> {
    return this.http.patch<ApiResponse<ServiceTicket>>(`${this.apiUrl}/tickets/${ticketId}/description`, { description });
  }
}
