export type DeviceStatus = 'ONLINE' | 'OFFLINE' | 'BROKEN' | 'REPAIRING' | 'WAITING_TECH' | 'TECH_COMING';
export type QualityLevel = 'EXCELLENT' | 'MODERATE' | 'POOR';

export interface Device {
  id: number;
  ipAddress: string;
  aliasName?: string;
  status: DeviceStatus;
  qualityPercent?: number;
  qualityLevel?: QualityLevel;
  lastUpdated?: string;
}

export interface HistoryReading {
  qualityPercent: number;
  qualityLevel: QualityLevel;
  recordedAt: string;
}

export interface DeviceHistory {
  deviceId: number;
  aliasName?: string;
  range: string;
  readings: HistoryReading[];
}
