package com.takeitclean.technician.dto;

import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TicketResponse {
    private Long id;
    private Long deviceId;
    private String deviceName;
    private String ipAddress;
    private TicketStatus status;
    private String description;
    private Double qualityAtCall;
    private String calledAt;
    private String completedAt;
    private String technicianName;
    private String ownerUsername;
}
