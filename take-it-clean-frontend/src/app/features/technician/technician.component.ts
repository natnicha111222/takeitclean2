import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TicketService } from './ticket.service';
import { ServiceTicket, TicketStatus } from '../../shared/models';
import { AuthService } from '../auth/auth.service';

@Component({
  selector: 'app-technician',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './technician.component.html',
})
export class TechnicianComponent implements OnInit {
  tickets: ServiceTicket[] = [];
  activeTab: string = 'ALL';
  isLoading = false;
  isTechnician = false;
  showCancelDialog = false;
  showDetailDialog = false;
  selectedTicketId?: number;
  selectedTicket?: ServiceTicket;
  editingDescription = '';

  get canEditDescription(): boolean {
    if (!this.selectedTicket) return false;
    const currentUsername = this.authService.getUsername();
    return this.selectedTicket.status === 'WAITING' && 
           this.selectedTicket.ownerUsername === currentUsername;
  }

  tabs = [
    { key: 'ALL', label: 'ทั้งหมด' },
    { key: 'WAITING', label: 'รอช่าง' },
    { key: 'TECH_COMING', label: 'ช่างกำลังมา' },
    { key: 'COMPLETED', label: 'เสร็จสิ้น' }
  ];

  constructor(private ticketService: TicketService, private authService: AuthService) {}

  ngOnInit(): void {
    this.isTechnician = this.authService.getRole() === 'TECHNICIAN';
    this.loadTickets();
  }

  loadTickets(): void {
    this.isLoading = true;
    const status = this.activeTab === 'ALL' ? undefined : this.activeTab as TicketStatus;
    this.ticketService.getTickets(status).subscribe({
      next: res => {
        this.isLoading = false;
        if (res.success && res.data) {
          const statusOrder: Record<string, number> = { WAITING: 0, TECH_COMING: 1, COMPLETED: 2 };
          this.tickets = res.data.sort((a, b) => {
            const statusDiff = (statusOrder[a.status] ?? 99) - (statusOrder[b.status] ?? 99);
            if (statusDiff !== 0) return statusDiff;
            return new Date(b.calledAt).getTime() - new Date(a.calledAt).getTime();
          });
        }
      },
      error: () => this.isLoading = false
    });
  }

  selectTab(tab: string): void {
    this.activeTab = tab;
    this.loadTickets();
  }

  confirmCancel(ticketId: number): void {
    this.selectedTicketId = ticketId;
    this.showCancelDialog = true;
  }

  cancelTicket(): void {
    if (!this.selectedTicketId) return;
    this.ticketService.cancelTicket(this.selectedTicketId).subscribe({
      next: () => { this.showCancelDialog = false; this.loadTickets(); },
      error: () => this.showCancelDialog = false
    });
  }

  updateStatus(ticketId: number, status: TicketStatus): void {
    this.ticketService.updateStatus(ticketId, status).subscribe({
      next: () => this.loadTickets()
    });
  }

  openDetail(ticket: ServiceTicket): void {
    this.selectedTicket = ticket;
    this.editingDescription = ticket.description;
    this.showDetailDialog = true;
    console.log('[DEBUG] ownerUsername:', ticket.ownerUsername, '| currentUser:', this.authService.getUsername(), '| status:', ticket.status);
  }

  saveDescription(): void {
    if (!this.selectedTicket) return;
    this.ticketService.updateDescription(this.selectedTicket.id, this.editingDescription).subscribe({
      next: res => {
        if (res.success && res.data) {
          const idx = this.tickets.findIndex(t => t.id === this.selectedTicket!.id);
          if (idx >= 0) this.tickets[idx].description = res.data!.description;
        }
        this.showDetailDialog = false;
        this.loadTickets();
      },
      error: () => this.showDetailDialog = false
    });
  }

  getStatusLabel(status: TicketStatus): string {
    const labels: Record<string, string> = {
      WAITING: 'รอช่าง', TECH_COMING: 'ช่างกำลังมา', COMPLETED: 'เสร็จสิ้น'
    };
    return labels[status] || status;
  }

  getStatusClass(status: TicketStatus): string {
    const classes: Record<string, string> = {
      WAITING: 'bg-yellow-100 text-yellow-700',
      TECH_COMING: 'bg-blue-100 text-blue-700',
      COMPLETED: 'bg-green-100 text-green-700'
    };
    return classes[status] || 'bg-gray-100 text-gray-700';
  }

  getStatusBadgeStyle(status: TicketStatus): string {
    switch (status) {
      case 'WAITING': return 'background: #fef3c7; color: #633806';
      case 'TECH_COMING': return 'background: #374151; color: #f2f0f0';
      case 'COMPLETED': return 'background: #d1fae5; color: #376145';
      default: return 'background: #f3f4f6; color: #9ca3af';
    }
  }
}
