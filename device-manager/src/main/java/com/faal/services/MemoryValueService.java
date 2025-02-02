package com.faal.services;

import com.faal.model.ProjectionModel;
import com.faal.model.MemoryValueDto;
import com.faal.model.MemoryValueSocketRequestParams;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service Interface for managing {@link MemoryValueDto}.
 */
public interface MemoryValueService {
    /**
     * Save a memoryValue.
     *
     * @param memoryValue the entity to save.
     * @return the persisted entity.
     */
    MemoryValueDto save(MemoryValueDto memoryValue);

    /**
     * Partially updates a memoryValue.
     *
     * @param memoryValue the entity to update partially.
     * @return the persisted entity.
     */
    Optional<MemoryValueDto> partialUpdate(MemoryValueDto memoryValue);

    /**
     * Get all the memoryValues.
     *
     * @return the list of entities.
     */
    Page<MemoryValueDto> findAll(Pageable pageable);

    /**
     * Get the "id" memoryValue.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<MemoryValueDto> findOne(Long id);

    /**
     * Delete the "id" memoryValue.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<ProjectionModel> readMemoryValuesAutocomplete(LocalDateTime creationStart, LocalDateTime creationEnd, List<String> memoryAddressCode, List<String> memoryAddressId, List<String> memoryAddressName, Long deviceId);

    Page<MemoryValueDto> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationUpdateStart, LocalDateTime creationUpdateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> memoryAddressCode, List<String> memoryAddressId, List<String> memoryAddressName, Long deviceId, Pageable pageable);

    Map<String, Object> generateRealtimeValues(String code, MemoryValueSocketRequestParams params, Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics);
    Map<String, MemoryValueDto> getRealtimeCurrentValue(String code, Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics);
}
