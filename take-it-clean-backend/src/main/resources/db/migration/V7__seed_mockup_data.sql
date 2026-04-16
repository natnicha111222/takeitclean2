-- Seed data for development/testing
-- Password: 'password123' (bcrypt hashed with strength 10)

-- Users
INSERT INTO users (username, email, password_hash, role) VALUES
('somchai', 'somchai@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'USER'),
('somsak', 'somsak@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'TECHNICIAN');

-- Devices (owned by somchai)
INSERT INTO devices (ip_address, user_id, status) VALUES
('192.168.1.101', 1, 'ONLINE'),
('192.168.1.102', 1, 'ONLINE'),
('192.168.1.103', 1, 'BROKEN'),
('192.168.1.104', 1, 'OFFLINE');

-- Device Aliases
INSERT INTO device_aliases (device_id, user_id, alias_name) VALUES
(1, 1, 'ห้องนอน'),
(2, 1, 'ห้องนั่งเล่น'),
(3, 1, 'ห้องครัว'),
(4, 1, 'ห้องทำงาน');

-- Air Quality Readings (recent data)
INSERT INTO air_quality_readings (device_id, raw_value, quality_percent, quality_level, recorded_at) VALUES
-- ห้องนอน (EXCELLENT)
(1, 880, 88.0, 'EXCELLENT', NOW() - INTERVAL 5 SECOND),
(1, 875, 87.5, 'EXCELLENT', NOW() - INTERVAL 10 SECOND),
(1, 870, 87.0, 'EXCELLENT', NOW() - INTERVAL 15 SECOND),
(1, 865, 86.5, 'EXCELLENT', NOW() - INTERVAL 20 SECOND),
(1, 860, 86.0, 'EXCELLENT', NOW() - INTERVAL 25 SECOND),
-- ห้องนั่งเล่น (MODERATE)
(2, 450, 45.0, 'MODERATE', NOW() - INTERVAL 5 SECOND),
(2, 460, 46.0, 'MODERATE', NOW() - INTERVAL 10 SECOND),
(2, 440, 44.0, 'MODERATE', NOW() - INTERVAL 15 SECOND),
-- ห้องครัว (POOR)
(3, 180, 18.0, 'POOR', NOW() - INTERVAL 5 SECOND),
(3, 175, 17.5, 'POOR', NOW() - INTERVAL 10 SECOND),
(3, 170, 17.0, 'POOR', NOW() - INTERVAL 15 SECOND);

-- Service Tickets
INSERT INTO service_tickets (device_id, user_id, technician_id, status, description, quality_at_call, called_at, completed_at) VALUES
-- ห้องครัว: รอช่าง
(3, 1, NULL, 'WAITING', 'คุณภาพแอร์ต่ำมาก (18%) ต้องตรวจสอบ', 18.0, NOW() - INTERVAL 10 MINUTE, NULL),
-- ห้องนั่งเล่น: ช่างกำลังมา
(2, 1, 2, 'TECH_COMING', 'คุณภาพแอร์ปานกลาง ต้องการตรวจสอบ', 45.0, NOW() - INTERVAL 30 MINUTE, NULL),
-- ห้องนอน: เสร็จสิ้น (เมื่อวาน)
(1, 1, 2, 'COMPLETED', 'ตรวจสอบประจำปี', 88.0, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 22 HOUR);
