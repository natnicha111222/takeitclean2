import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TicketService } from './ticket.service';

describe('TicketService', () => {
  let service: TicketService;
  let httpMock: HttpTestingController;

  const mockTicketsResponse = {
    success: true, message: 'Success', code: 'SUCCESS',
    data: [
      { id: 1, deviceId: 3, deviceName: 'ห้องครัว', ipAddress: '192.168.1.103', status: 'WAITING', description: 'คุณภาพแอร์ต่ำ', calledAt: '2026-04-10T09:00:00Z' },
      { id: 2, deviceId: 2, deviceName: 'ห้องนั่งเล่น', ipAddress: '192.168.1.102', status: 'TECH_COMING', description: 'ตรวจสอบ', calledAt: '2026-04-10T08:30:00Z', technicianName: 'ช่างสมศักดิ์' }
    ],
    timestamp: new Date().toISOString()
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [TicketService]
    });
    service = TestBed.inject(TicketService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch all tickets', () => {
    service.getTickets().subscribe(res => {
      expect(res.success).toBeTrue();
      expect(res.data?.length).toBe(2);
    });

    const req = httpMock.expectOne(req => req.url.includes('/tickets') && !req.url.includes('status'));
    expect(req.request.method).toBe('GET');
    req.flush(mockTicketsResponse);
  });

  it('should fetch tickets filtered by status', () => {
    service.getTickets('WAITING').subscribe(res => {
      expect(res.success).toBeTrue();
    });

    const req = httpMock.expectOne(req => req.url.includes('status=WAITING'));
    expect(req.request.method).toBe('GET');
    req.flush({ ...mockTicketsResponse, data: [mockTicketsResponse.data[0]] });
  });

  it('should create ticket', () => {
    const createReq = { deviceId: 3, description: 'คุณภาพแอร์ต่ำ' };
    service.createTicket(createReq).subscribe(res => {
      expect(res.success).toBeTrue();
    });

    const req = httpMock.expectOne(req => req.url.includes('/tickets') && req.method === 'POST');
    expect(req.request.body).toEqual(createReq);
    req.flush({ success: true, message: 'Success', code: 'SUCCESS', data: mockTicketsResponse.data[0], timestamp: '' });
  });

  it('should cancel ticket', () => {
    service.cancelTicket(1).subscribe();
    const req = httpMock.expectOne(req => req.url.includes('/tickets/1') && req.method === 'DELETE');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should update ticket status', () => {
    service.updateStatus(2, 'COMPLETED').subscribe(res => {
      expect(res.success).toBeTrue();
    });

    const req = httpMock.expectOne(req => req.url.includes('/tickets/2/status') && req.method === 'PUT');
    expect(req.request.body).toEqual({ status: 'COMPLETED' });
    req.flush({ success: true, message: 'Success', code: 'SUCCESS', data: null, timestamp: '' });
  });
});
