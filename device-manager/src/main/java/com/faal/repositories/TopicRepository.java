package com.faal.repositories;

import com.faal.entities.TopicEntity;
import com.faal.model.TopicDto;
import com.faal.repositories.custom.TopicRepositoryCustom;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TopicRepository extends JpaRepository<TopicEntity, Long>, QuerydslPredicateExecutor<TopicEntity>, TopicRepositoryCustom {

    Optional<TopicEntity> findByName(String name);

    //Optional<TopicEntity> findByDeviceId(Long deviceId);
}
