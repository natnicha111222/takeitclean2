package com.takeitclean.device.service;

import com.takeitclean.common.entity.*;
import com.takeitclean.common.entity.AirQualityReading.QualityLevel;
import com.takeitclean.common.entity.Device.DeviceStatus;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.device.dto.*;
import com.takeitclean.device.repository.*;
import com.takeitclean.settings.repository.DeviceAliasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final AirQualityReadingRepository readingRepository;
    private final DeviceAliasRepository aliasRepository;
    private final SensorDataProcessor processor;

    @Transactional(readOnly = true)
    public List<DeviceResponse> getDevicesForUser(Long userId) {
        List<Device> devices = deviceRepository.findByUserId(userId);
        Map<Long, String> aliases = aliasRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(a -> a.getDevice().getId(), DeviceAlias::getAliasName));

        return devices.stream().map(device -> {
            Optional<AirQualityReading> latest = readingRepository.findLatestByDeviceId(device.getId());
            return DeviceResponse.builder()
                    .id(device.getId())
                    .ipAddress(device.getIpAddress())
                    .aliasName(aliases.get(device.getId()))
                    .status(device.getStatus())
                    .qualityPercent(latest.map(AirQualityReading::getQualityPercent).orElse(null))
                    .qualityLevel(latest.map(AirQualityReading::getQualityLevel).orElse(null))
                    .lastUpdated(latest.map(r -> r.getRecordedAt().toString()).orElse(null))
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    public SensorDataResponse recordSensorData(SensorDataRequest request) {
        List<Device> devices = deviceRepository.findAll().stream()
                .filter(d -> d.getIpAddress().equals(request.getIpAddress()))
                .collect(Collectors.toList());

        if (devices.isEmpty()) throw AppException.notFound("Device not found: " + request.getIpAddress());

        double percent = processor.convertToPercent(request.getRawValue());
        QualityLevel level = processor.determineLevel(percent);

        for (Device device : devices) {
            AirQualityReading reading = AirQualityReading.builder()
                    .device(device)
                    .rawValue(request.getRawValue())
                    .qualityPercent(percent)
                    .qualityLevel(level)
                    .recordedAt(LocalDateTime.now())
                    .build();
            readingRepository.save(reading);

            DeviceStatus newStatus = percent < 40 ? DeviceStatus.BROKEN : DeviceStatus.ONLINE;
            if (device.getStatus() != DeviceStatus.WAITING_TECH && device.getStatus() != DeviceStatus.TECH_COMING) {
                device.setStatus(newStatus);
                deviceRepository.save(device);
            }
        }

        return new SensorDataResponse(percent, level);
    }

    @Transactional(readOnly = true)
    public HistoryResponse getHistory(Long deviceId, Long userId, String range) {
        deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> AppException.notFound("Device not found"));

        LocalDateTime after;
        if ("6h".equals(range)) {
            after = LocalDateTime.now().minusHours(6);
        } else if ("1d".equals(range)) {
            after = LocalDateTime.now().minusDays(1);
        } else if ("1w".equals(range)) {
            after = LocalDateTime.now().minusWeeks(1);
        } else {
            after = LocalDateTime.now().minusHours(1);
        }

        List<AirQualityReading> readings = readingRepository
                .findByDeviceIdAndRecordedAtAfterOrderByRecordedAtDesc(deviceId, after);

        String aliasName = aliasRepository.findByDeviceIdAndUserId(deviceId, userId)
                .map(DeviceAlias::getAliasName).orElse(null);

        return HistoryResponse.builder()
                .deviceId(deviceId)
                .aliasName(aliasName)
                .range(range)
                .readings(readings.stream().map(r -> HistoryResponse.ReadingDto.builder()
                        .qualityPercent(r.getQualityPercent())
                        .qualityLevel(r.getQualityLevel())
                        .recordedAt(r.getRecordedAt().toString())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
