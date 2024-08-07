package com.faal.repositories;

import com.faal.entities.MemoryAddressEntity;
import com.faal.model.MemoryAddressDto;
import com.faal.repositories.custom.MemoryAddressRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemoryAddressRepository extends JpaRepository<MemoryAddressEntity, Long>, QuerydslPredicateExecutor<MemoryAddressEntity>, MemoryAddressRepositoryCustom {

    Optional<MemoryAddressEntity> findByCode(String code);

    Optional<MemoryAddressEntity> findByName(String code);

    Optional<MemoryAddressEntity> findByAddress(String code);

    List<MemoryAddressEntity> findByDeviceId(Long deviceId);
}
