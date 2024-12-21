package com.faal.services.impl;

import com.faal.entities.MemoryAddressEntity;
import com.faal.mappers.MemoryAddressMapper;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;
import com.faal.repositories.MemoryAddressRepository;
import com.faal.services.MemoryAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;

/**
 * Service Implementation for managing {@link MemoryAddressEntity}.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MemoryAddressServiceImpl implements MemoryAddressService {


    private final MemoryAddressRepository memoryAddressRepository;

    private final MemoryAddressMapper memoryAddressMapper;

    @Override
    public MemoryAddressDto save(MemoryAddressDto memoryAddressDTO) {
        log.info("Request to save MemoryAddress : {}", memoryAddressDTO);

        final MemoryAddressEntity memoryAddress = memoryAddressMapper.toEntity(memoryAddressDTO);

        if (StringUtils.isEmpty(memoryAddress.getCode())){
            memoryAddress.setCode(""+ Calendar.getInstance().getTimeInMillis());
        }

        memoryAddressRepository.save(memoryAddress);

        return memoryAddressMapper.toDto(memoryAddress);
    }

    @Override
    public Optional<MemoryAddressDto> partialUpdate(MemoryAddressDto memoryAddressDTO) {
        log.info("Request to partially update MemoryAddress : {}", memoryAddressDTO);

        return memoryAddressRepository
            .findById(memoryAddressDTO.getId())
            .map(existingMemoryAddress -> {
                memoryAddressMapper.partialUpdate(existingMemoryAddress, memoryAddressDTO);
                return existingMemoryAddress;
            })
            .map(memoryAddressRepository::save)
            .map(memoryAddressMapper::toDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<MemoryAddressDto> findAll(Pageable pageable) {
        log.info("Request to get all memory address");
        return memoryAddressRepository.findAll(pageable).map(memoryAddressMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MemoryAddressDto> findOne(Long id) {
        log.info("Request to get MemoryAddressDto : {}", id);
        return memoryAddressRepository.findById(id).map(memoryAddressMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete MemoryAddress : {}", id);
        memoryAddressRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return memoryAddressRepository.count();
    }

    @Override
    public List<AggregationAutoComplete> readMemoryAddresssAutocomplete() {
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).map(memoryAddressMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<MemoryAddressDto> readMemoryAddressByFilters(String name, String address, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, Long deviceId, Pageable pageable) {
        return memoryAddressRepository.readMemoryAddressByFilters(name, address, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, deviceId, pageable).map(memoryAddressMapper::toDto);
    }

    @Override
    public Optional<MemoryAddressDto> findByCode(String code) {
        return memoryAddressRepository.findByCode(code).map(memoryAddressMapper::toDto);
    }

    @Override
    public List<MemoryAddressDto> findByDeviceId(Long deviceId) {
        return memoryAddressRepository.findByDeviceId(deviceId).stream().map(memoryAddressMapper::toDto).toList();
    }

    @Override
    public boolean isValid(MemoryAddressDto ma) {

        return findByDeviceId(ma.getDevice().getId())
                .stream()
                .parallel()
                .noneMatch(memoryAddressDto ->
                    ma.getCode().equals(memoryAddressDto.getCode()) ||
                    ma.getName().equals(memoryAddressDto.getName()) ||
                    ma.getAddress().equals(memoryAddressDto.getAddress())
                );

    }
}
