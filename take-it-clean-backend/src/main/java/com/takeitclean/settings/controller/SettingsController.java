package com.takeitclean.settings.controller;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.common.response.ApiResponse;
import com.takeitclean.settings.dto.*;
import com.takeitclean.settings.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;
    private final UserRepository userRepository;

    private Long resolveUserId(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> AppException.notFound("User not found")).getId();
    }

    @PutMapping("/devices/{id}/alias")
    public ResponseEntity<ApiResponse<Void>> setAlias(
            @PathVariable Long id,
            @AuthenticationPrincipal String username,
            @Valid @RequestBody SetAliasRequest request) {
        settingsService.setAlias(id, resolveUserId(username), request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/devices")
    public ResponseEntity<ApiResponse<Void>> addDevice(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody AddDeviceRequest request) {
        settingsService.addDevice(resolveUserId(username), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(null));
    }

    @DeleteMapping("/devices/{id}")
    public ResponseEntity<Void> removeDevice(
            @PathVariable Long id,
            @AuthenticationPrincipal String username) {
        settingsService.removeDevice(id, resolveUserId(username));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/app-info")
    public ResponseEntity<ApiResponse<AppInfoResponse>> getAppInfo(
            @AuthenticationPrincipal String username) {
        return ResponseEntity.ok(ApiResponse.success(settingsService.getAppInfo(resolveUserId(username))));
    }
}
