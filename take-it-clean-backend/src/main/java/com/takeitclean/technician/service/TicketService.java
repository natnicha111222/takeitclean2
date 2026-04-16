package com.takeitclean.technician.service;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.entity.*;
import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.device.repository.DeviceRepository;
import com.takeitclean.device.repository.AirQualityReadingRepository;
import com.takeitclean.settings.repository.DeviceAliasRepository;
import com.takeitclean.technician.dto.*;
import com.takeitclean.technician.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final DeviceRepository deviceRepository;
    private final AirQualityReadingRepository readingRepository;
    private final DeviceAliasRepository aliasRepository;
    private final UserRepository userRepository;

    @Transactional
    public TicketResponse createTicket(Long userId, CreateTicketRequest request) {
        // Check no active ticket
        ticketRepository.findByDeviceIdAndStatusIn(request.getDeviceId(),
                List.of(TicketStatus.WAITING, TicketStatus.TECH_COMING))
                .ifPresent(t -> { throw AppException.conflict("มีการเรียกช่างอยู่แล้ว"); });

        Device device = deviceRepository.findByIdAndUserId(request.getDeviceId(), userId)
                .orElseThrow(() -> AppException.notFound("Device not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));

        Double qualityAtCall = readingRepository.findLatestByDeviceId(device.getId())
                .map(AirQualityReading::getQualityPercent).orElse(null);

        String description = request.getDescription() != null ? request.getDescription()
                : buildAutoDescription(device, qualityAtCall);

        ServiceTicket ticket = ServiceTicket.builder()
                .device(device)
                .user(user)
                .description(description)
                .qualityAtCall(qualityAtCall)
                .build();

        ticket = ticketRepository.save(ticket);
        device.setStatus(Device.DeviceStatus.WAITING_TECH);
        deviceRepository.save(device);

        return toResponse(ticket, device, userId);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getTickets(Long userId, String role, String status) {
        List<ServiceTicket> tickets;
        if ("TECHNICIAN".equals(role)) {
            if (status != null) {
                TicketStatus ts = TicketStatus.valueOf(status);
                if (ts == TicketStatus.WAITING) {
                    // ช่างเห็น ticket รอช่างทั้งหมด
                    tickets = ticketRepository.findByStatus(ts);
                } else {
                    // ช่างเห็น ticket ที่ตัวเองรับแล้ว
                    tickets = ticketRepository.findByTechnicianIdAndStatus(userId, ts);
                }
            } else {
                // ช่างเห็น: ticket ที่ตัวเองรับ + ticket ที่ยัง WAITING
                tickets = ticketRepository.findByTechnicianIdOrStatus(userId, TicketStatus.WAITING);
            }
        } else {
            tickets = status != null
                    ? ticketRepository.findByUserIdAndStatus(userId, TicketStatus.valueOf(status))
                    : ticketRepository.findByUserId(userId);
        }
        return tickets.stream().map(t -> toResponse(t, t.getDevice(), userId)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId, Long userId) {
        ServiceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> AppException.notFound("Ticket not found"));
        return toResponse(ticket, ticket.getDevice(), userId);
    }

    @Transactional
    public TicketResponse updateStatus(Long ticketId, Long technicianId, UpdateStatusRequest request) {
        ServiceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> AppException.notFound("Ticket not found"));

        validateTransition(ticket.getStatus(), request.getStatus());

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> AppException.notFound("Technician not found"));

        ticket.setStatus(request.getStatus());
        ticket.setTechnician(technician);

        if (request.getStatus() == TicketStatus.TECH_COMING) {
            ticket.getDevice().setStatus(Device.DeviceStatus.TECH_COMING);
        } else if (request.getStatus() == TicketStatus.COMPLETED) {
            ticket.setCompletedAt(LocalDateTime.now());
            ticket.getDevice().setStatus(Device.DeviceStatus.ONLINE);
        }

        deviceRepository.save(ticket.getDevice());
        ticket = ticketRepository.save(ticket);
        return toResponse(ticket, ticket.getDevice(), technicianId);
    }

    @Transactional
    public TicketResponse updateDescription(Long ticketId, Long userId, UpdateDescriptionRequest request) {
        ServiceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> AppException.notFound("Ticket not found"));

        if (ticket.getStatus() != TicketStatus.WAITING) {
            throw AppException.badRequest("แก้ไขได้เฉพาะ ticket ที่อยู่ในสถานะ 'รอช่าง' เท่านั้น");
        }

        if (!ticket.getUser().getId().equals(userId)) {
            throw AppException.badRequest("ไม่มีสิทธิ์แก้ไข ticket นี้");
        }

        ticket.setDescription(request.getDescription());
        ticket = ticketRepository.save(ticket);
        return toResponse(ticket, ticket.getDevice(), userId);
    }

    @Transactional
    public void cancelTicket(Long ticketId, Long userId) {
        ServiceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> AppException.notFound("Ticket not found"));

        if (ticket.getStatus() != TicketStatus.WAITING) {
            throw AppException.badRequest("ยกเลิกได้เฉพาะ ticket ที่อยู่ในสถานะ 'รอช่าง' เท่านั้น");
        }

        ticket.getDevice().setStatus(Device.DeviceStatus.ONLINE);
        deviceRepository.save(ticket.getDevice());
        ticketRepository.delete(ticket);
    }

    private void validateTransition(TicketStatus from, TicketStatus to) {
        boolean valid = (from == TicketStatus.WAITING && to == TicketStatus.TECH_COMING)
                || (from == TicketStatus.TECH_COMING && to == TicketStatus.COMPLETED);
        if (!valid) {
            throw AppException.badRequest("การเปลี่ยนสถานะไม่ถูกต้อง: " + from + " → " + to);
        }
    }

    private String buildAutoDescription(Device device, Double quality) {
        if (quality != null && quality < 40) {
            return String.format("คุณภาพแอร์ต่ำมาก (%.0f%%) ต้องตรวจสอบ", quality);
        }
        return "ต้องการตรวจสอบเครื่องปรับอากาศ";
    }

    private TicketResponse toResponse(ServiceTicket ticket, Device device, Long userId) {
        String aliasName = aliasRepository.findByDeviceIdAndUserId(device.getId(), userId)
                .map(DeviceAlias::getAliasName).orElse(device.getIpAddress());

        return TicketResponse.builder()
                .id(ticket.getId())
                .deviceId(device.getId())
                .deviceName(aliasName)
                .ipAddress(device.getIpAddress())
                .status(ticket.getStatus())
                .description(ticket.getDescription())
                .qualityAtCall(ticket.getQualityAtCall())
                .calledAt(ticket.getCalledAt() != null ? ticket.getCalledAt().toString() : null)
                .completedAt(ticket.getCompletedAt() != null ? ticket.getCompletedAt().toString() : null)
                .technicianName(ticket.getTechnician() != null ? ticket.getTechnician().getUsername() : null)
                .ownerUsername(ticket.getUser().getUsername())
                .build();
    }
}
