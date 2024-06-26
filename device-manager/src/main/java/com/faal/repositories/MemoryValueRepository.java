package com.faal.repositories;

import com.faal.entities.MemoryValueEntity;
import com.faal.repositories.custom.MemoryValueRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MemoryValueRepository extends JpaRepository<MemoryValueEntity, Long>, QuerydslPredicateExecutor<MemoryValueEntity>, MemoryValueRepositoryCustom {

}
