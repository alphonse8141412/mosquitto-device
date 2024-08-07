package com.faal.services;

import com.faal.model.AggregationAutoComplete;
import com.faal.model.TopicDto;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link TopicDto}.
 */
public interface TopicService {
    /**
     * Save a device.
     *
     * @param device the entity to save.
     * @return the persisted entity.
     */
    TopicDto save(TopicDto device);

    /**
     * Partially updates a device.
     *
     * @param device the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TopicDto> partialUpdate(TopicDto device);

    /**
     * Get all the devices.
     *
     * @return the list of entities.
     */
    Page<TopicDto> findAll(Pageable pageable);

    /**
     * Get the "id" device.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TopicDto> findOne(Long id);

    /**
     * Delete the "id" device.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<AggregationAutoComplete> readTopicsAutocomplete();

    Page<TopicDto> readTopicsByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<Long> brokers, Pageable pageable);

    Optional<TopicDto> findByName(String name);

    Optional<TopicDto> findByDeviceId(Long deviceId);
}
