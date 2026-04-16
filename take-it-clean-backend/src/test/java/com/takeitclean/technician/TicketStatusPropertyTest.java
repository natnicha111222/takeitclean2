package com.takeitclean.technician;

import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import com.takeitclean.common.exception.AppException;
import net.jqwik.api.*;

import static org.assertj.core.api.Assertions.*;

class TicketStatusPropertyTest {

    private void validateTransition(TicketStatus from, TicketStatus to) {
        boolean valid = (from == TicketStatus.WAITING && to == TicketStatus.TECH_COMING)
                || (from == TicketStatus.TECH_COMING && to == TicketStatus.COMPLETED);
        if (!valid) throw AppException.badRequest("Invalid transition: " + from + " → " + to);
    }

    @Example
    void validTransitionsAlwaysSucceed() {
        assertThatNoException().isThrownBy(() -> validateTransition(TicketStatus.WAITING, TicketStatus.TECH_COMING));
        assertThatNoException().isThrownBy(() -> validateTransition(TicketStatus.TECH_COMING, TicketStatus.COMPLETED));
    }

    @Example
    void invalidTransitionsAlwaysFail() {
        assertThatThrownBy(() -> validateTransition(TicketStatus.WAITING, TicketStatus.COMPLETED))
                .isInstanceOf(AppException.class);
        assertThatThrownBy(() -> validateTransition(TicketStatus.TECH_COMING, TicketStatus.WAITING))
                .isInstanceOf(AppException.class);
        assertThatThrownBy(() -> validateTransition(TicketStatus.COMPLETED, TicketStatus.WAITING))
                .isInstanceOf(AppException.class);
    }

    @Property
    void completedIsTerminalState(@ForAll TicketStatus anyStatus) {
        assertThatThrownBy(() -> validateTransition(TicketStatus.COMPLETED, anyStatus))
                .isInstanceOf(AppException.class);
    }
}
