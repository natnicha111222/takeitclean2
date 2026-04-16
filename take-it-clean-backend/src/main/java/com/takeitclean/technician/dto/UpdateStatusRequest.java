package com.takeitclean.technician.dto;

import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull private TicketStatus status;
}
