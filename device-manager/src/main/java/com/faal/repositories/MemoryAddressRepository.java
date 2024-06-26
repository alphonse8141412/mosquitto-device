package com.faal.repositories;

import com.faal.entities.MemoryAddressEntity;
import com.faal.repositories.custom.MemoryAddressRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MemoryAddressRepository extends JpaRepository<MemoryAddressEntity, Long>, QuerydslPredicateExecutor<MemoryAddressEntity>, MemoryAddressRepositoryCustom {

}
