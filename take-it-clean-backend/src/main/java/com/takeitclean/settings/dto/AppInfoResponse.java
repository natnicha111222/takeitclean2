package com.takeitclean.settings.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AppInfoResponse {
    private String appName;
    private String version;
    private Long deviceCount;
    private String developer;
    private String lastUpdated;
}
