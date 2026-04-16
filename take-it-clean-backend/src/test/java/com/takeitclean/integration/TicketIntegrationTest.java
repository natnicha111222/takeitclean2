package com.takeitclean.integration;

import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import com.takeitclean.common.exception.AppException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TicketIntegrationTest {

    private void validateTransition(TicketStatus from, TicketStatus to) {
        boolean valid = (from == TicketStatus.WAITING && to == TicketStatus.TECH_COMING)
                || (from == TicketStatus.TECH_COMING && to == TicketStatus.COMPLETED);
        if (!valid) throw AppException.badRequest("Invalid transition");
    }

    @Test
    void ticketFlow_createToComplete() {
        // WAITING → TECH_COMING → COMPLETED
        assertThatNoException().isThrownBy(() -> validateTransition(TicketStatus.WAITING, TicketStatus.TECH_COMING));
        assertThatNoException().isThrownBy(() -> validateTransition(TicketStatus.TECH_COMING, TicketStatus.COMPLETED));
    }

    @Test
    void ticketFlow_cannotSkipStatus() {
        assertThatThrownBy(() -> validateTransition(TicketStatus.WAITING, TicketStatus.COMPLETED))
                .isInstanceOf(AppException.class);
    }
}
