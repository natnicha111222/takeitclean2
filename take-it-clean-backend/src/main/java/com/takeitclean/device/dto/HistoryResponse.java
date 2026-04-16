package com.takeitclean.device.dto;

import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class HistoryResponse {
    private Long deviceId;
    private String aliasName;
    private String range;
    private List<ReadingDto> readings;

    @Data
    @Builder
    public static class ReadingDto {
        private Double qualityPercent;
        private QualityLevel qualityLevel;
        private String recordedAt;
    }
}
