package com.takeitclean.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "air_quality_readings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirQualityReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "raw_value", nullable = false)
    private Double rawValue;

    @Column(name = "quality_percent", nullable = false)
    private Double qualityPercent;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality_level", nullable = false)
    private QualityLevel qualityLevel;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    public enum QualityLevel { EXCELLENT, MODERATE, POOR }
}
