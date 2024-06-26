package com.faal.services;

import com.faal.model.AggregationAutoComplete;
import com.faal.model.DeviceTypeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link DeviceTypeDto}.
 */
public interface DeviceTypeService {
    /**
     * Save a deviceType.
     *
     * @param deviceType the entity to save.
     * @return the persisted entity.
     */
    DeviceTypeDto save(DeviceTypeDto deviceType);

    /**
     * Partially updates a deviceType.
     *
     * @param deviceType the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DeviceTypeDto> partialUpdate(DeviceTypeDto deviceType);

    /**
     * Get all the deviceTypes.
     *
     * @return the list of entities.
     */
    Page<DeviceTypeDto> findAll(Pageable pageable);

    /**
     * Get the "id" deviceType.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DeviceTypeDto> findOne(Long id);

    /**
     * Delete the "id" deviceType.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<AggregationAutoComplete> readDeviceTypesAutocomplete();

    Page<DeviceTypeDto> readDeviceTypesByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Pageable pageable);

}
