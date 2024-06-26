package com.faal.repositories.custom;

import com.faal.entities.MemoryAddressEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
public interface MemoryAddressRepositoryCustom {

    Page<MemoryAddressEntity> readMemoryAddressByFilters(String name, String address, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Long deviceId, Pageable pageable);
}
