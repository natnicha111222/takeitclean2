package com.takeitclean.device.repository;

import com.takeitclean.common.entity.AirQualityReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AirQualityReadingRepository extends JpaRepository<AirQualityReading, Long> {
    List<AirQualityReading> findByDeviceIdAndRecordedAtAfterOrderByRecordedAtDesc(
            Long deviceId, LocalDateTime after);

    @Query("SELECT r FROM AirQualityReading r WHERE r.device.id = :deviceId ORDER BY r.recordedAt DESC LIMIT 1")
    Optional<AirQualityReading> findLatestByDeviceId(@Param("deviceId") Long deviceId);
}
