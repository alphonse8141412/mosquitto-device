package com.faal.repositories.custom;

import com.faal.entities.DeviceTypeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface DeviceTypeRepositoryCustom {

    Page<DeviceTypeEntity> readDeviceTypesByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Pageable pageable);
}
