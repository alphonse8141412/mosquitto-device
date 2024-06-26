package com.faal.repositories.custom.impl;

import com.faal.entities.TopicEntity;
import com.faal.entities.QTopicEntity;
import com.faal.repositories.custom.TopicRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public class TopicRepositoryImpl implements TopicRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<TopicEntity> readTopicsByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<Long> brokers, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QTopicEntity qTopicEntity = QTopicEntity.topicEntity;

        if(lastUpdateStart != null){
            builder.and(qTopicEntity.lastUpdate.goe(lastUpdateStart));
        }

        if(lastUpdateEnd != null){
            builder.and(qTopicEntity.lastUpdate.loe(lastUpdateEnd));
        }

        if(creationDateStart != null){
            builder.and(qTopicEntity.creationDate.goe(creationDateStart));
        }

        if(creationDateEnd != null){
            builder.and(qTopicEntity.creationDate.loe(creationDateEnd));
        }

        if(name != null){
            builder.and(qTopicEntity.name.eq(name));
        }

        if(brokers != null && !brokers.isEmpty()){
            builder.and(qTopicEntity.broker.id.in(brokers));
        }

        _BuildPageableJpaQuery<TopicEntity> buildPageableJpaQuery = new _BuildPageableJpaQuery<>();
        return buildPageableJpaQuery.builder(entityManager, builder, qTopicEntity, pageable);
    }
}
