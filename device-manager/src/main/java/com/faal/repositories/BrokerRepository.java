package com.faal.repositories;

import com.faal.entities.BrokerEntity;
import com.faal.model.BrokerDto;
import com.faal.repositories.custom.BrokerRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BrokerRepository extends JpaRepository<BrokerEntity, Long>, QuerydslPredicateExecutor<BrokerEntity>, BrokerRepositoryCustom {
}
