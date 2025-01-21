package com.faal.services;

import com.faal.model.ProjectionModel;
import com.faal.model.BrokerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link BrokerDto}.
 */
public interface BrokerService {
    /**
     * Save a broker.
     *
     * @param broker the entity to save.
     * @return the persisted entity.
     */
    BrokerDto save(BrokerDto broker);

    /**
     * Partially updates a broker.
     *
     * @param broker the entity to update partially.
     * @return the persisted entity.
     */
    Optional<BrokerDto> partialUpdate(BrokerDto broker);

    /**
     * Get all the brokers.
     *
     * @return the list of entities.
     */
    Page<BrokerDto> findAll(Pageable pageable);

    /**
     * Get the "id" broker.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<BrokerDto> findOne(Long id);

    /**
     * Delete the "id" broker.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<ProjectionModel> readBrokersAutocomplete();

    Page<BrokerDto> readBrokersByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> topics, Pageable pageable);

    List<BrokerDto> findByTopics(List<String> topics);

    List<BrokerDto> getAll();
}
