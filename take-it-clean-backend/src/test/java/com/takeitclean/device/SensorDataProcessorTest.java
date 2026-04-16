package com.takeitclean.device;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import com.takeitclean.device.service.SensorDataProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

class SensorDataProcessorTest {

    private SensorDataProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new SensorDataProcessor();
    }

    @Test
    void convertToPercent_withZero_returnsZero() {
        assertThat(processor.convertToPercent(0)).isEqualTo(0.0);
    }

    @Test
    void convertToPercent_withMax_returns100() {
        assertThat(processor.convertToPercent(1000)).isEqualTo(100.0);
    }

    @Test
    void convertToPercent_withNegative_returnsZero() {
        assertThat(processor.convertToPercent(-100)).isEqualTo(0.0);
    }

    @Test
    void convertToPercent_withOverMax_returns100() {
        assertThat(processor.convertToPercent(2000)).isEqualTo(100.0);
    }

    @Test
    void convertToPercent_with880_returns88() {
        assertThat(processor.convertToPercent(880)).isEqualTo(88.0);
    }

    @Test
    void convertToPercent_with180_returns18() {
        assertThat(processor.convertToPercent(180)).isEqualTo(18.0);
    }

    @ParameterizedTest
    @CsvSource({
        "70.0, EXCELLENT",
        "100.0, EXCELLENT",
        "88.0, EXCELLENT",
        "69.9, MODERATE",
        "40.0, MODERATE",
        "55.0, MODERATE",
        "39.9, POOR",
        "18.0, POOR",
        "0.0, POOR"
    })
    void determineLevel_returnsCorrectLevel(double percent, QualityLevel expected) {
        assertThat(processor.determineLevel(percent)).isEqualTo(expected);
    }

    @Test
    void determineLevel_atExcellentBoundary_returnsExcellent() {
        assertThat(processor.determineLevel(70.0)).isEqualTo(QualityLevel.EXCELLENT);
    }

    @Test
    void determineLevel_justBelowExcellent_returnsModerate() {
        assertThat(processor.determineLevel(69.9)).isEqualTo(QualityLevel.MODERATE);
    }

    @Test
    void determineLevel_atModerateBoundary_returnsModerate() {
        assertThat(processor.determineLevel(40.0)).isEqualTo(QualityLevel.MODERATE);
    }

    @Test
    void determineLevel_justBelowModerate_returnsPoor() {
        assertThat(processor.determineLevel(39.9)).isEqualTo(QualityLevel.POOR);
    }
}
