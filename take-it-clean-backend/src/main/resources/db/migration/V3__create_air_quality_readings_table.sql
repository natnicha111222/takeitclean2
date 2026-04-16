CREATE TABLE air_quality_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL,
    raw_value DOUBLE NOT NULL,
    quality_percent DOUBLE NOT NULL,
    quality_level ENUM('EXCELLENT','MODERATE','POOR') NOT NULL,
    recorded_at TIMESTAMP NOT NULL,
    INDEX idx_device_recorded (device_id, recorded_at),
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE
);
