package com.faal.repositories.custom;

import com.faal.entities.MemoryValueEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface MemoryValueRepositoryCustom {

    Page<MemoryValueEntity> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationUpdateStart, LocalDateTime creationUpdateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String memoryAddress, String memoryAddressName, Long deviceId, Pageable pageable);
}
