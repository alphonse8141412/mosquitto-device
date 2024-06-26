package com.faal.repositories.custom;

import com.faal.entities.TopicEntity;
import com.faal.model.TopicDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface TopicRepositoryCustom {

    Page<TopicEntity> readTopicsByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<Long> brokers, Pageable pageable);
}
