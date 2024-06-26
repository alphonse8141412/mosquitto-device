package com.faal.services.impl;

import com.faal.entities.DeviceTypeEntity;
import com.faal.mappers.DeviceTypeMapper;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.DeviceTypeDto;
import com.faal.repositories.DeviceTypeRepository;
import com.faal.services.DeviceTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Implementation for managing {@link DeviceTypeEntity}.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DeviceTypeServiceImpl implements DeviceTypeService {


    private final DeviceTypeRepository deviceTypeRepository;

    private final DeviceTypeMapper deviceTypeMapper;

    @Override
    public DeviceTypeDto save(DeviceTypeDto deviceTypeDTO) {
        log.info("Request to save DeviceType : {}", deviceTypeDTO);

        final DeviceTypeEntity deviceType = deviceTypeMapper.toEntity(deviceTypeDTO);

        deviceTypeRepository.save(deviceType);

        return deviceTypeMapper.toDto(deviceType);
    }

    @Override
    public Optional<DeviceTypeDto> partialUpdate(DeviceTypeDto deviceTypeDTO) {
        log.info("Request to partially update DeviceType : {}", deviceTypeDTO);

        return deviceTypeRepository
            .findById(deviceTypeDTO.getId())
            .map(existingDeviceType -> {
                deviceTypeMapper.partialUpdate(existingDeviceType, deviceTypeDTO);
                return existingDeviceType;
            })
            .map(deviceTypeRepository::save)
            .map(deviceTypeMapper::toDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<DeviceTypeDto> findAll(Pageable pageable) {
        log.info("Request to get all device type");
        return deviceTypeRepository.findAll(pageable).map(deviceTypeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeviceTypeDto> findOne(Long id) {
        log.info("Request to get DeviceTypeDto : {}", id);
        return deviceTypeRepository.findById(id).map(deviceTypeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete DeviceType : {}", id);
        deviceTypeRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return deviceTypeRepository.count();
    }

    @Override
    public List<AggregationAutoComplete> readDeviceTypesAutocomplete() {
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).map(deviceTypeMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<DeviceTypeDto> readDeviceTypesByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Pageable pageable) {
        return deviceTypeRepository.readDeviceTypesByFilters(name, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, pageable).map(deviceTypeMapper::toDto);
    }

}
