package com.takeitclean.device.dto;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import com.takeitclean.common.entity.Device.DeviceStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeviceResponse {
    private Long id;
    private String ipAddress;
    private String aliasName;
    private DeviceStatus status;
    private Double qualityPercent;
    private QualityLevel qualityLevel;
    private String lastUpdated;
}
