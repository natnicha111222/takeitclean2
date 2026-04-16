package com.takeitclean.technician.repository;

import com.takeitclean.common.entity.ServiceTicket;
import com.takeitclean.common.entity.ServiceTicket.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<ServiceTicket, Long> {
    List<ServiceTicket> findByUserId(Long userId);
    List<ServiceTicket> findByUserIdAndStatus(Long userId, TicketStatus status);
    List<ServiceTicket> findByTechnicianId(Long technicianId);
    List<ServiceTicket> findByTechnicianIdAndStatus(Long technicianId, TicketStatus status);
    Optional<ServiceTicket> findByDeviceIdAndStatusIn(Long deviceId, List<TicketStatus> statuses);
    List<ServiceTicket> findByStatus(TicketStatus status);
    List<ServiceTicket> findByTechnicianIdOrStatus(Long technicianId, TicketStatus status);
}
