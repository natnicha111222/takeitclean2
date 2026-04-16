package com.takeitclean.settings.repository;

import com.takeitclean.common.entity.DeviceAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeviceAliasRepository extends JpaRepository<DeviceAlias, Long> {
    List<DeviceAlias> findByUserId(Long userId);
    Optional<DeviceAlias> findByDeviceIdAndUserId(Long deviceId, Long userId);
}
