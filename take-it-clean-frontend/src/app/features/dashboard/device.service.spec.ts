import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { DeviceService } from './device.service';

describe('DeviceService', () => {
  let service: DeviceService;
  let httpMock: HttpTestingController;

  const mockDevicesResponse = {
    success: true, message: 'Success', code: 'SUCCESS',
    data: [
      { id: 1, ipAddress: '192.168.1.101', aliasName: 'ห้องนอน', status: 'ONLINE', qualityPercent: 88, qualityLevel: 'EXCELLENT' },
      { id: 2, ipAddress: '192.168.1.102', aliasName: 'ห้องนั่งเล่น', status: 'ONLINE', qualityPercent: 45, qualityLevel: 'MODERATE' },
      { id: 3, ipAddress: '192.168.1.103', aliasName: 'ห้องครัว', status: 'BROKEN', qualityPercent: 18, qualityLevel: 'POOR' },
      { id: 4, ipAddress: '192.168.1.104', aliasName: 'ห้องทำงาน', status: 'OFFLINE' }
    ],
    timestamp: new Date().toISOString()
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [DeviceService]
    });
    service = TestBed.inject(DeviceService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    service.stopPolling();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch devices from API', () => {
    service.getDevices().subscribe(res => {
      expect(res.success).toBeTrue();
      expect(res.data?.length).toBe(4);
      expect(res.data?.[0].aliasName).toBe('ห้องนอน');
    });

    const req = httpMock.expectOne(req => req.url.includes('/devices'));
    expect(req.request.method).toBe('GET');
    req.flush(mockDevicesResponse);
  });

  it('should update devices$ after loadDevices', () => {
    service.loadDevices();

    const req = httpMock.expectOne(req => req.url.includes('/devices'));
    req.flush(mockDevicesResponse);

    service.devices$.subscribe(devices => {
      expect(devices.length).toBe(4);
    });
  });

  it('should stop polling without error', () => {
    expect(() => service.stopPolling()).not.toThrow();
  });
});
