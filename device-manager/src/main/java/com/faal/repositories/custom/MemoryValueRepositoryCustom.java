package com.faal.repositories.custom;

import com.faal.entities.MemoryValueEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface MemoryValueRepositoryCustom {

    Page<MemoryValueEntity> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationUpdateStart, LocalDateTime creationUpdateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> memoryAddressCode, List<String> memoryAddressId, List<String> memoryAddressName, Long deviceId, Pageable pageable);
}
