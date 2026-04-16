export type TicketStatus = 'WAITING' | 'TECH_COMING' | 'COMPLETED';

export interface ServiceTicket {
  id: number;
  deviceId: number;
  deviceName: string;
  ipAddress: string;
  status: TicketStatus;
  description: string;
  qualityAtCall?: number;
  calledAt: string;
  completedAt?: string;
  technicianName?: string;
  ownerUsername?: string;
}

export interface CreateTicketRequest {
  deviceId: number;
  description: string;
}
