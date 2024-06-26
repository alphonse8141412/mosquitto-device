package com.faal.repositories;

import com.faal.entities.DeviceTypeEntity;
import com.faal.repositories.custom.DeviceTypeRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceTypeRepository extends JpaRepository<DeviceTypeEntity, Long>, QuerydslPredicateExecutor<DeviceTypeEntity>, DeviceTypeRepositoryCustom {

}
