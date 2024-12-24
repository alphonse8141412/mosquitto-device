package com.faal.services;

import com.faal.model.AggregationAutoComplete;
import com.faal.model.MemoryAddressDto;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link MemoryAddressDto}.
 */
public interface MemoryAddressService {
    /**
     * Save a memoryAddress.
     *
     * @param memoryAddress the entity to save.
     * @return the persisted entity.
     */
    MemoryAddressDto save(MemoryAddressDto memoryAddress) throws SchedulerException;

    /**
     * Partially updates a memoryAddress.
     *
     * @param memoryAddress the entity to update partially.
     * @return the persisted entity.
     */
    Optional<MemoryAddressDto> partialUpdate(MemoryAddressDto memoryAddress) throws SchedulerException;

    /**
     * Get all the memoryAddresss.
     *
     * @return the list of entities.
     */
    Page<MemoryAddressDto> findAll(Pageable pageable);

    /**
     * Get the "id" memoryAddress.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<MemoryAddressDto> findOne(Long id);

    /**
     * Delete the "id" memoryAddress.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<AggregationAutoComplete> readMemoryAddresssAutocomplete();

    Page<MemoryAddressDto> readMemoryAddressByFilters(String name, String address, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Long deviceId, Pageable pageable);

    Optional<MemoryAddressDto> findByCode(String code);
    List<MemoryAddressDto> findByDeviceId(Long code);

    boolean isValid(MemoryAddressDto memoryAddress);
}
