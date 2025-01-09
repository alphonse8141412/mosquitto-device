package com.faal.repositories.custom.impl;

import com.faal.entities.MemoryValueEntity;
import com.faal.entities.QMemoryValueEntity;
import com.faal.repositories.custom.MemoryValueRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public class MemoryValueRepositoryImpl implements MemoryValueRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<MemoryValueEntity> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> memoryAddressCode, List<String> memoryAddressId, List<String> memoryAddressName, Long deviceId, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QMemoryValueEntity qMemoryValueEntity = QMemoryValueEntity.memoryValueEntity;

        if(valueStart != null){
            builder.and(qMemoryValueEntity.value.eq(valueStart));
        }

        if(valueEnd != null){
            builder.and(qMemoryValueEntity.value.eq(valueEnd));
        }

        if(creationDateStart != null){
            builder.and(qMemoryValueEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qMemoryValueEntity.creationDate.loe(creationDateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qMemoryValueEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qMemoryValueEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(memoryAddressCode != null && !memoryAddressCode.isEmpty()){
            builder.and(qMemoryValueEntity.memoryAddress.code.in(memoryAddressCode));
        }

        if(memoryAddressId != null && !memoryAddressId.isEmpty()){
            builder.and(qMemoryValueEntity.memoryAddress.code.in(memoryAddressId));
        }

        if(memoryAddressName != null && !memoryAddressName.isEmpty()){
            builder.and(qMemoryValueEntity.memoryAddress.name.in(memoryAddressName));
        }

        if (deviceId != null){
            builder.and(qMemoryValueEntity.memoryAddress.device.id.eq(deviceId));
        }

        _BuildPageableJpaQuery<MemoryValueEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qMemoryValueEntity, pageable);
    }
}
