package com.takeitclean.device.controller;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.common.response.ApiResponse;
import com.takeitclean.device.dto.*;
import com.takeitclean.device.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final UserRepository userRepository;

    @GetMapping("/devices")
    public ResponseEntity<ApiResponse<List<DeviceResponse>>> getDevices(
            @AuthenticationPrincipal String username) {
        Long userId = userRepository.findByUsername(username)
                .orElseThrow(() -> AppException.notFound("User not found")).getId();
        return ResponseEntity.ok(ApiResponse.success(deviceService.getDevicesForUser(userId)));
    }

    @PostMapping("/sensor/data")
    public ResponseEntity<ApiResponse<SensorDataResponse>> recordSensorData(
            @Valid @RequestBody SensorDataRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(deviceService.recordSensorData(request)));
    }

    @GetMapping("/devices/{id}/history")
    public ResponseEntity<ApiResponse<HistoryResponse>> getHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1h") String range,
            @AuthenticationPrincipal String username) {
        Long userId = userRepository.findByUsername(username)
                .orElseThrow(() -> AppException.notFound("User not found")).getId();
        return ResponseEntity.ok(ApiResponse.success(deviceService.getHistory(id, userId, range)));
    }
}
