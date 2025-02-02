package com.faal.services;

import com.faal.enumerate.DeviceStatus;
import com.faal.model.ProjectionModel;
import com.faal.model.DeviceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link DeviceDto}.
 */
public interface DeviceService {
    /**
     * Save a device.
     *
     * @param device the entity to save.
     * @return the persisted entity.
     */
    DeviceDto save(DeviceDto device);

    /**
     * Partially updates a device.
     *
     * @param device the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DeviceDto> partialUpdate(DeviceDto device);

    /**
     * Get all the devices.
     *
     * @return the list of entities.
     */
    Page<DeviceDto> findAll(Pageable pageable);

    /**
     * Get the "id" device.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DeviceDto> findOne(Long id);

    /**
     * Delete the "id" device.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    Long count();

    List<ProjectionModel> readDevicesAutocomplete(List<String> names, List<String> codes);

    Page<DeviceDto> readDevicesByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String ipAddress, String serialAddress, String model, String producer, DeviceStatus status, String location, List<Long> memoryAddress, Long topicIn, Long topicOut, String deviceType, Pageable pageable);
    DeviceDto findByTopicName(String name);
}
