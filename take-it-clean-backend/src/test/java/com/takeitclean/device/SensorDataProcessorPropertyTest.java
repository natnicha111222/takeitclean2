package com.takeitclean.device;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import com.takeitclean.device.service.SensorDataProcessor;
import net.jqwik.api.*;
import net.jqwik.api.constraints.DoubleRange;

import static org.assertj.core.api.Assertions.*;

class SensorDataProcessorPropertyTest {

    private final SensorDataProcessor processor = new SensorDataProcessor();

    @Property
    void qualityPercentAlwaysInRange(@ForAll double rawValue) {
        double percent = processor.convertToPercent(rawValue);
        assertThat(percent).isBetween(0.0, 100.0);
    }

    @Property
    void qualityLevelConsistentWithPercent(
            @ForAll @DoubleRange(min = 0, max = 100) double percent) {
        QualityLevel level = processor.determineLevel(percent);
        if (percent >= 70.0) {
            assertThat(level).isEqualTo(QualityLevel.EXCELLENT);
        } else if (percent >= 40.0) {
            assertThat(level).isEqualTo(QualityLevel.MODERATE);
        } else {
            assertThat(level).isEqualTo(QualityLevel.POOR);
        }
    }

    @Example
    void boundaryValuesCorrect() {
        assertThat(processor.determineLevel(70.0)).isEqualTo(QualityLevel.EXCELLENT);
        assertThat(processor.determineLevel(69.9)).isEqualTo(QualityLevel.MODERATE);
        assertThat(processor.determineLevel(40.0)).isEqualTo(QualityLevel.MODERATE);
        assertThat(processor.determineLevel(39.9)).isEqualTo(QualityLevel.POOR);
        assertThat(processor.determineLevel(0.0)).isEqualTo(QualityLevel.POOR);
        assertThat(processor.determineLevel(100.0)).isEqualTo(QualityLevel.EXCELLENT);
    }

    @Property
    void conversionIsMonotonic(
            @ForAll @DoubleRange(min = 0, max = 1000) double raw1,
            @ForAll @DoubleRange(min = 0, max = 1000) double raw2) {
        Assume.that(raw1 <= raw2);
        assertThat(processor.convertToPercent(raw1))
                .isLessThanOrEqualTo(processor.convertToPercent(raw2));
    }
}
