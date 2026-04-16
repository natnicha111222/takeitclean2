import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceCardComponent } from './device-card.component';
import { Device } from '../../../shared/models';

describe('DeviceCardComponent', () => {
  let component: DeviceCardComponent;
  let fixture: ComponentFixture<DeviceCardComponent>;

  const mockDevice: Device = {
    id: 1,
    ipAddress: '192.168.1.101',
    aliasName: 'ห้องนอน',
    status: 'ONLINE',
    qualityPercent: 88,
    qualityLevel: 'EXCELLENT'
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeviceCardComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DeviceCardComponent);
    component = fixture.componentInstance;
    component.device = mockDevice;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show alias name when available', () => {
    expect(component.deviceName).toBe('ห้องนอน');
  });

  it('should show IP when no alias', () => {
    component.device = { ...mockDevice, aliasName: undefined };
    expect(component.deviceName).toBe('192.168.1.101');
  });

  it('should show call button when quality is POOR', () => {
    component.device = { ...mockDevice, qualityLevel: 'POOR', qualityPercent: 18 };
    expect(component.showCallButton).toBeTrue();
  });

  it('should not show call button when quality is EXCELLENT', () => {
    expect(component.showCallButton).toBeFalse();
  });

  it('should show call button when device is BROKEN', () => {
    component.device = { ...mockDevice, status: 'BROKEN' };
    expect(component.showCallButton).toBeTrue();
  });

  it('should return correct quality label for EXCELLENT', () => {
    expect(component.qualityLabel).toBe('ดีเยี่ยม');
  });

  it('should return correct quality label for MODERATE', () => {
    component.device = { ...mockDevice, qualityLevel: 'MODERATE' };
    expect(component.qualityLabel).toBe('ปานกลาง');
  });

  it('should return correct quality label for POOR', () => {
    component.device = { ...mockDevice, qualityLevel: 'POOR' };
    expect(component.qualityLabel).toBe('แย่');
  });

  it('should emit callTechnician event when button clicked', () => {
    component.device = { ...mockDevice, qualityLevel: 'POOR', qualityPercent: 18 };
    spyOn(component.callTechnician, 'emit');
    component.callTechnician.emit(component.device);
    expect(component.callTechnician.emit).toHaveBeenCalledWith(component.device);
  });
});
