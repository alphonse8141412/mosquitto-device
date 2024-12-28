package com.faal.repositories;

import com.faal.entities.DeviceEntity;
import com.faal.repositories.custom.DeviceRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, Long>, QuerydslPredicateExecutor<DeviceEntity>, DeviceRepositoryCustom {

    Optional<DeviceEntity> findByTopicInNameOrTopicOutName(String topicInName, String topicOutName);
}
