package com.faal.repositories.custom;

import com.faal.entities.DeviceEntity;
import com.faal.enumerate.DeviceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface DeviceRepositoryCustom {

    Page<DeviceEntity> readDevicesByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String ipAddress, String serialAddress, String model, String producer, DeviceStatus status, String location, List<Long> memoryAddress, Long topicIn, Long topicOut, String deviceType, Pageable pageable);

    Page<DeviceEntity> readDevicesAutocomplete(List<String> names, List<String> codes);
}
