package com.faal.repositories.custom.impl;

import com.faal.entities.MemoryAddressEntity;
import com.faal.entities.QMemoryAddressEntity;
import com.faal.repositories.custom.MemoryAddressRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public class MemoryAddressRepositoryImpl implements MemoryAddressRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<MemoryAddressEntity> readMemoryAddressByFilters(String name, String address, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Long deviceId, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QMemoryAddressEntity qMemoryAddressEntity = QMemoryAddressEntity.memoryAddressEntity;

        if(StringUtils.isNotEmpty(name)){
            builder.and(qMemoryAddressEntity.name.eq(name));
        }

        if(StringUtils.isNotEmpty(address)){
            builder.and(qMemoryAddressEntity.address.eq(address));
        }

        if(creationDateStart != null){
            builder.and(qMemoryAddressEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qMemoryAddressEntity.creationDate.loe(creationDateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qMemoryAddressEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qMemoryAddressEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(deviceId != null){
            builder.and(qMemoryAddressEntity.device.id.eq(deviceId));
        }

        _BuildPageableJpaQuery<MemoryAddressEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qMemoryAddressEntity, pageable);
    }
}
