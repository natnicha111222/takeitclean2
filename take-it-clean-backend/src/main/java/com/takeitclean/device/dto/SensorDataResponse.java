package com.takeitclean.device.dto;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SensorDataResponse {
    private Double qualityPercent;
    private QualityLevel qualityLevel;
}
