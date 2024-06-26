package com.faal.repositories;

import com.faal.entities.DeviceEntity;
import com.faal.enumerate.DeviceStatus;
import com.faal.model.DeviceDto;
import com.faal.repositories.custom.DeviceRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, Long>, QuerydslPredicateExecutor<DeviceEntity>, DeviceRepositoryCustom {

}
