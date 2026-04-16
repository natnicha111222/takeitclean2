package com.takeitclean.common.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "device_aliases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "alias_name", nullable = false, length = 100)
    private String aliasName;
}
