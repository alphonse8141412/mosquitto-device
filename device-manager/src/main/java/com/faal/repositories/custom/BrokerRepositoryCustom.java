package com.faal.repositories.custom;

import com.faal.entities.BrokerEntity;
import com.faal.entities.DeviceEntity;
import com.faal.enumerate.DeviceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface BrokerRepositoryCustom {

    Page<BrokerEntity> readBrokersByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> topics, Pageable pageable);
}
