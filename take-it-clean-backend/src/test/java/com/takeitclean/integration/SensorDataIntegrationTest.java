package com.takeitclean.integration;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import com.takeitclean.device.service.SensorDataProcessor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SensorDataIntegrationTest {

    private final SensorDataProcessor processor = new SensorDataProcessor();

    @Test
    void sensorData_conversionAndClassification_endToEnd() {
        // Simulate sensor sending raw value 880 (should be EXCELLENT)
        double percent = processor.convertToPercent(880.0);
        QualityLevel level = processor.determineLevel(percent);

        assertThat(percent).isEqualTo(88.0);
        assertThat(level).isEqualTo(QualityLevel.EXCELLENT);
    }

    @Test
    void sensorData_lowQuality_classifiedAsPoor() {
        double percent = processor.convertToPercent(180.0);
        QualityLevel level = processor.determineLevel(percent);

        assertThat(percent).isEqualTo(18.0);
        assertThat(level).isEqualTo(QualityLevel.POOR);
    }
}
