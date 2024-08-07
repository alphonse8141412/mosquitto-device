package com.faal.repositories.custom.impl;

import com.faal.entities.BrokerEntity;
import com.faal.entities.QBrokerEntity;
import com.faal.repositories.custom.BrokerRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public class BrokerRepositoryImpl implements BrokerRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<BrokerEntity> readBrokersByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> topics, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QBrokerEntity qBrokerEntity = QBrokerEntity.brokerEntity;

        if(StringUtils.isNotEmpty(name)){
            builder.and(qBrokerEntity.name.eq(name));
        }

        if(creationDateStart != null){
            builder.and(qBrokerEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qBrokerEntity.creationDate.loe(creationDateEnd));
        }

        if(lastUpdateStart != null){
            builder.and(qBrokerEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qBrokerEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(topics != null && !topics.isEmpty()){
            builder.and(qBrokerEntity.topics.any().name.in(topics));
        }

        _BuildPageableJpaQuery<BrokerEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qBrokerEntity, pageable);
    }
}
