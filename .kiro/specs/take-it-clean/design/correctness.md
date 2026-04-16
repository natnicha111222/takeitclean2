# Correctness Properties (PBT)

## Overview
ใช้ Property-Based Testing (PBT) ด้วย **jqwik** (Java) เพื่อตรวจสอบ correctness properties ของ business logic หลัก

---

## Property 1: Quality Conversion Correctness

**Component**: `SensorDataProcessor`
**Description**: การแปลงค่าดิบจาก sensor เป็น % และระดับคุณภาพต้องถูกต้องเสมอ

**Properties**:

```java
// P1: quality_percent ต้องอยู่ระหว่าง 0-100 เสมอ
@Property
void qualityPercentAlwaysInRange(@ForAll double rawValue) {
    double percent = processor.convertToPercent(rawValue);
    assertThat(percent).isBetween(0.0, 100.0);
}

// P2: quality_level ต้องสอดคล้องกับ quality_percent เสมอ
@Property
void qualityLevelConsistentWithPercent(@ForAll @DoubleRange(min=0, max=100) double percent) {
    QualityLevel level = processor.determineLevel(percent);
    if (percent >= 70.0) assertThat(level).isEqualTo(QualityLevel.EXCELLENT);
    else if (percent >= 40.0) assertThat(level).isEqualTo(QualityLevel.MODERATE);
    else assertThat(level).isEqualTo(QualityLevel.POOR);
}

// P3: boundary values ต้องถูกต้อง
@Property
void boundaryValuesCorrect() {
    assertThat(processor.determineLevel(70.0)).isEqualTo(QualityLevel.EXCELLENT);
    assertThat(processor.determineLevel(69.9)).isEqualTo(QualityLevel.MODERATE);
    assertThat(processor.determineLevel(40.0)).isEqualTo(QualityLevel.MODERATE);
    assertThat(processor.determineLevel(39.9)).isEqualTo(QualityLevel.POOR);
}
```

---

## Property 2: Ticket Status Transition Validity

**Component**: `TicketService`
**Description**: การเปลี่ยนสถานะ ticket ต้องเป็นไปตาม flow เท่านั้น

**Valid Flow**: WAITING → TECH_COMING → COMPLETED

**Properties**:

```java
// P4: การเปลี่ยนสถานะที่ถูกต้องต้องสำเร็จเสมอ
@Property
void validTransitionsAlwaysSucceed(
    @ForAll @From("validTransitions") Pair<TicketStatus, TicketStatus> transition
) {
    TicketStatus from = transition.first();
    TicketStatus to = transition.second();
    assertThatNoException().isThrownBy(() -> ticketService.validateTransition(from, to));
}

// P5: การเปลี่ยนสถานะที่ไม่ถูกต้องต้องล้มเหลวเสมอ
@Property
void invalidTransitionsAlwaysFail(
    @ForAll @From("invalidTransitions") Pair<TicketStatus, TicketStatus> transition
) {
    TicketStatus from = transition.first();
    TicketStatus to = transition.second();
    assertThatThrownBy(() -> ticketService.validateTransition(from, to))
        .isInstanceOf(AppException.class);
}

// P6: COMPLETED เป็น terminal state — ไม่สามารถเปลี่ยนสถานะได้อีก
@Property
void completedIsTerminalState(@ForAll TicketStatus anyStatus) {
    assertThatThrownBy(() -> ticketService.validateTransition(TicketStatus.COMPLETED, anyStatus))
        .isInstanceOf(AppException.class);
}
```

**Valid Transitions**: WAITING→TECH_COMING, TECH_COMING→COMPLETED
**Invalid Transitions**: WAITING→COMPLETED, COMPLETED→anything, TECH_COMING→WAITING

---

## Property 3: Device Ownership Isolation

**Component**: `DeviceService`
**Description**: User ต้องเห็นเฉพาะ device ของตัวเองเท่านั้น

**Properties**:

```java
// P7: devices ที่ return ต้องเป็นของ user นั้นทั้งหมด
@Property
void devicesAlwaysBelongToRequestingUser(@ForAll Long userId) {
    List<Device> devices = deviceService.getDevicesForUser(userId);
    assertThat(devices).allMatch(d -> d.getUserId().equals(userId));
}
```

---

## Test Setup

```xml
<!-- pom.xml -->
<dependency>
    <groupId>net.jqwik</groupId>
    <artifactId>jqwik</artifactId>
    <version>1.8.x</version>
    <scope>test</scope>
</dependency>
```

```bash
# รัน PBT tests
mvn test -Dtest="*PropertyTest"
```
