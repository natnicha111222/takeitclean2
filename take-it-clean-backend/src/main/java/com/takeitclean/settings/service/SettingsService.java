package com.takeitclean.settings.service;

import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.common.entity.*;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.device.repository.DeviceRepository;
import com.takeitclean.settings.dto.*;
import com.takeitclean.settings.repository.DeviceAliasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final DeviceRepository deviceRepository;
    private final DeviceAliasRepository aliasRepository;
    private final UserRepository userRepository;

    @Transactional
    public void setAlias(Long deviceId, Long userId, SetAliasRequest request) {
        Device device = deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> AppException.notFound("Device not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));

        DeviceAlias alias = aliasRepository.findByDeviceIdAndUserId(deviceId, userId)
                .orElse(DeviceAlias.builder().device(device).user(user).build());
        alias.setAliasName(request.getAliasName());
        aliasRepository.save(alias);
    }

    @Transactional
    public Device addDevice(Long userId, AddDeviceRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));

        if (deviceRepository.existsByIpAddressAndUserId(request.getIpAddress(), userId)) {
            throw AppException.conflict("IP address already exists");
        }

        return deviceRepository.save(Device.builder()
                .ipAddress(request.getIpAddress())
                .user(user)
                .build());
    }

    @Transactional
    public void removeDevice(Long deviceId, Long userId) {
        Device device = deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> AppException.notFound("Device not found"));
        deviceRepository.delete(device);
    }

    public AppInfoResponse getAppInfo(Long userId) {
        long deviceCount = deviceRepository.findByUserId(userId).size();
        return AppInfoResponse.builder()
                .appName("Take it Clean")
                .version("1.0.0")
                .deviceCount(deviceCount)
                .developer("TakeITSolution")
                .lastUpdated("มี.ค. 2026")
                .build();
    }
}
