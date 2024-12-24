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

public class MemoryValueRepositoryImpl implements MemoryValueRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<MemoryValueEntity> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationUpdateStart, LocalDateTime creationUpdateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String memoryAddress, String memoryAddressName, Long deviceId, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QMemoryValueEntity qMemoryValueEntity = QMemoryValueEntity.memoryValueEntity;

        if(valueStart != null){
            builder.and(qMemoryValueEntity.value.eq(valueStart));
        }

        if(valueEnd != null){
            builder.and(qMemoryValueEntity.value.eq(valueEnd));
        }

        if(creationUpdateStart != null){
            builder.and(qMemoryValueEntity.creationDate.goe(creationUpdateStart));
        }

        if(creationUpdateEnd != null){
            builder.and(qMemoryValueEntity.creationDate.loe(creationUpdateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qMemoryValueEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qMemoryValueEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(memoryAddress != null){
            builder.and(qMemoryValueEntity.memoryAddress.address.eq(memoryAddress));
        }

        if(memoryAddressName != null){
            builder.and(qMemoryValueEntity.memoryAddress.name.eq(memoryAddressName));
        }

        if (deviceId != null){
            builder.and(qMemoryValueEntity.memoryAddress.device.id.eq(deviceId));
        }

        _BuildPageableJpaQuery<MemoryValueEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qMemoryValueEntity, pageable);
    }
}
