package com.takeitclean.device.service;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import org.springframework.stereotype.Component;

@Component
public class SensorDataProcessor {

    private static final double EXCELLENT_THRESHOLD = 70.0;
    private static final double MODERATE_THRESHOLD = 40.0;
    private static final double MAX_RAW_VALUE = 1000.0;

    public double convertToPercent(double rawValue) {
        double clamped = Math.max(0.0, Math.min(rawValue, MAX_RAW_VALUE));
        return (clamped / MAX_RAW_VALUE) * 100.0;
    }

    public QualityLevel determineLevel(double qualityPercent) {
        if (qualityPercent >= EXCELLENT_THRESHOLD) return QualityLevel.EXCELLENT;
        if (qualityPercent >= MODERATE_THRESHOLD) return QualityLevel.MODERATE;
        return QualityLevel.POOR;
    }
}
