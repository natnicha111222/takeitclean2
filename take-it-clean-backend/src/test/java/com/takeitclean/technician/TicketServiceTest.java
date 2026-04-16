package com.takeitclean.technician;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.entity.*;
import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.device.repository.AirQualityReadingRepository;
import com.takeitclean.device.repository.DeviceRepository;
import com.takeitclean.settings.repository.DeviceAliasRepository;
import com.takeitclean.technician.dto.CreateTicketRequest;
import com.takeitclean.technician.dto.UpdateStatusRequest;
import com.takeitclean.technician.repository.TicketRepository;
import com.takeitclean.technician.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock TicketRepository ticketRepository;
    @Mock DeviceRepository deviceRepository;
    @Mock AirQualityReadingRepository readingRepository;
    @Mock DeviceAliasRepository aliasRepository;
    @Mock UserRepository userRepository;
    @InjectMocks TicketService ticketService;

    private User mockUser;
    private Device mockDevice;

    @BeforeEach
    void setUp() {
        mockUser = User.builder().id(1L).username("somchai").role(User.Role.USER).build();
        mockDevice = Device.builder().id(1L).ipAddress("192.168.1.101").user(mockUser).status(Device.DeviceStatus.ONLINE).build();
    }

    @Test
    void createTicket_success() {
        CreateTicketRequest req = new CreateTicketRequest();
        req.setDeviceId(1L);
        req.setDescription("คุณภาพแอร์ต่ำ");

        when(ticketRepository.findByDeviceIdAndStatusIn(eq(1L), anyList())).thenReturn(Optional.empty());
        when(deviceRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockDevice));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(readingRepository.findLatestByDeviceId(1L)).thenReturn(Optional.empty());
        when(aliasRepository.findByDeviceIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        ServiceTicket savedTicket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser)
                .status(TicketStatus.WAITING).description("คุณภาพแอร์ต่ำ").build();
        when(ticketRepository.save(any())).thenReturn(savedTicket);

        var result = ticketService.createTicket(1L, req);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(TicketStatus.WAITING);
        verify(deviceRepository).save(any()); // device status updated
    }

    @Test
    void createTicket_whenActiveTicketExists_throwsConflict() {
        CreateTicketRequest req = new CreateTicketRequest();
        req.setDeviceId(1L);

        ServiceTicket existingTicket = ServiceTicket.builder().id(99L).status(TicketStatus.WAITING).build();
        when(ticketRepository.findByDeviceIdAndStatusIn(eq(1L), anyList())).thenReturn(Optional.of(existingTicket));

        assertThatThrownBy(() -> ticketService.createTicket(1L, req))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("มีการเรียกช่างอยู่แล้ว");
    }

    @Test
    void cancelTicket_whenWaiting_success() {
        ServiceTicket ticket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser).status(TicketStatus.WAITING).build();
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThatNoException().isThrownBy(() -> ticketService.cancelTicket(1L, 1L));
        verify(ticketRepository).delete(ticket);
    }

    @Test
    void cancelTicket_whenNotWaiting_throwsBadRequest() {
        ServiceTicket ticket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser).status(TicketStatus.TECH_COMING).build();
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.cancelTicket(1L, 1L))
                .isInstanceOf(AppException.class);
    }

    @Test
    void updateStatus_validTransition_success() {
        User technician = User.builder().id(2L).username("somsak").role(User.Role.TECHNICIAN).build();
        ServiceTicket ticket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser).status(TicketStatus.WAITING).build();

        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setStatus(TicketStatus.TECH_COMING);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(2L)).thenReturn(Optional.of(technician));
        when(aliasRepository.findByDeviceIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.empty());
        when(ticketRepository.save(any())).thenReturn(ticket);

        var result = ticketService.updateStatus(1L, 2L, req);
        assertThat(result).isNotNull();
    }

    @Test
    void updateStatus_invalidTransition_throwsBadRequest() {
        ServiceTicket ticket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser).status(TicketStatus.WAITING).build();

        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setStatus(TicketStatus.COMPLETED); // skip TECH_COMING

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.updateStatus(1L, 2L, req))
                .isInstanceOf(AppException.class);
    }

    @Test
    void getTickets_forUser_returnsUserTickets() {
        ServiceTicket ticket = ServiceTicket.builder()
                .id(1L).device(mockDevice).user(mockUser).status(TicketStatus.WAITING).build();
        when(ticketRepository.findByUserId(1L)).thenReturn(List.of(ticket));
        when(aliasRepository.findByDeviceIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.empty());

        var result = ticketService.getTickets(1L, "USER", null);
        assertThat(result).hasSize(1);
    }
}
