package com.faal.repositories.custom.impl;

import com.faal.entities.DeviceTypeEntity;
import com.faal.entities.QDeviceTypeEntity;
import com.faal.repositories.custom.DeviceTypeRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public class DeviceTypeRepositoryImpl implements DeviceTypeRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<DeviceTypeEntity> readDeviceTypesByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QDeviceTypeEntity qDeviceTypeEntity = QDeviceTypeEntity.deviceTypeEntity;

        if(StringUtils.isNotEmpty(name)){
            builder.and(qDeviceTypeEntity.name.eq(name));
        }

        if(creationDateStart != null){
            builder.and(qDeviceTypeEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qDeviceTypeEntity.creationDate.loe(creationDateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qDeviceTypeEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qDeviceTypeEntity.lastUpdate.loe(lastUpdateEnd));
        }

        _BuildPageableJpaQuery<DeviceTypeEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qDeviceTypeEntity, pageable);
    }
}
