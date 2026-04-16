package com.takeitclean.technician.controller;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.common.response.ApiResponse;
import com.takeitclean.technician.dto.*;
import com.takeitclean.technician.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    private Long resolveUserId(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> AppException.notFound("User not found")).getId();
    }

    private String resolveRole(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> AppException.notFound("User not found")).getRole().name();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TicketResponse>> createTicket(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody CreateTicketRequest request) {
        Long userId = resolveUserId(username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(ticketService.createTicket(userId, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TicketResponse>>> getTickets(
            @AuthenticationPrincipal String username,
            @RequestParam(required = false) String status) {
        Long userId = resolveUserId(username);
        String role = resolveRole(username);
        return ResponseEntity.ok(ApiResponse.success(ticketService.getTickets(userId, role, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal String username) {
        Long userId = resolveUserId(username);
        return ResponseEntity.ok(ApiResponse.success(ticketService.getTicket(id, userId)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TicketResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal String username,
            @Valid @RequestBody UpdateStatusRequest request) {
        Long userId = resolveUserId(username);
        return ResponseEntity.ok(ApiResponse.success(ticketService.updateStatus(id, userId, request)));
    }

    @PatchMapping("/{id}/description")
    public ResponseEntity<ApiResponse<TicketResponse>> updateDescription(
            @PathVariable Long id,
            @AuthenticationPrincipal String username,
            @RequestBody UpdateDescriptionRequest request) {
        Long userId = resolveUserId(username);
        return ResponseEntity.ok(ApiResponse.success(ticketService.updateDescription(id, userId, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal String username) {
        Long userId = resolveUserId(username);
        ticketService.cancelTicket(id, userId);
        return ResponseEntity.noContent().build();
    }
}
