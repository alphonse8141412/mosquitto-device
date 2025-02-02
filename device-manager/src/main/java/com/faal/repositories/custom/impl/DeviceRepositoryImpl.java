package com.faal.repositories.custom.impl;

import com.faal.entities.DeviceEntity;
import com.faal.entities.QDeviceEntity;
import com.faal.enumerate.DeviceStatus;
import com.faal.repositories.custom.DeviceRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public class DeviceRepositoryImpl implements DeviceRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<DeviceEntity> readDevicesByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String ipAddress, String serialAddress, String model, String producer, DeviceStatus status, String location, List<Long> memoryAddress, Long topicIn, Long topicOut, String deviceType, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QDeviceEntity qDeviceEntity = QDeviceEntity.deviceEntity;

        if(StringUtils.isNotEmpty(code)){
            builder.and(qDeviceEntity.code.eq(code));
        }

        if(StringUtils.isNotEmpty(name)){
            builder.and(qDeviceEntity.name.eq(name));
        }

        if(creationDateStart != null){
            builder.and(qDeviceEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qDeviceEntity.creationDate.loe(creationDateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qDeviceEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qDeviceEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(StringUtils.isNotEmpty(ipAddress)){
            builder.and(qDeviceEntity.ipAddress.eq(ipAddress));
        }

        if(StringUtils.isNotEmpty(serialAddress)){
            builder.and(qDeviceEntity.serialAddress.eq(serialAddress));
        }

        if(StringUtils.isNotEmpty(model)){
            builder.and(qDeviceEntity.model.eq(model));
        }

        if(StringUtils.isNotEmpty(producer)){
            builder.and(qDeviceEntity.producer.eq(producer));
        }

        if(status != null){
            builder.and(qDeviceEntity.status.eq(status));
        }

        if(StringUtils.isNotEmpty(location)){
            builder.and(qDeviceEntity.location.eq(location));
        }

        if(memoryAddress != null){
            builder.and(qDeviceEntity.memoryAddress.any().id.in(memoryAddress));
        }

        if(topicIn != null){
            builder.and(qDeviceEntity.topicIn.id.eq(topicIn));
        }

        if(topicOut != null){
            builder.and(qDeviceEntity.topicOut.id.eq(topicOut));
        }

        if(deviceType != null){
            builder.and(qDeviceEntity.deviceType.name.eq(deviceType));
        }

        _BuildPageableJpaQuery<DeviceEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qDeviceEntity, pageable);
    }

    @Override
    public Page<DeviceEntity> readDevicesAutocomplete(List<String> names, List<String> codes) {
        BooleanBuilder builder = new BooleanBuilder();
        QDeviceEntity qDeviceEntity = QDeviceEntity.deviceEntity;

        if(names != null && !names.isEmpty()){
            builder.and(qDeviceEntity.name.in(names));
        }

        if(codes != null && !codes.isEmpty()){
            builder.and(qDeviceEntity.code.in(codes));
        }

        _BuildPageableJpaQuery<DeviceEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qDeviceEntity, Pageable.ofSize(Integer.MAX_VALUE));
    }
}
