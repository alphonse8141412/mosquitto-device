package com.faal.services.impl;

import com.faal.entities.MemoryValueEntity;
import com.faal.mappers.MemoryValueMapper;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.MemoryValueDto;
import com.faal.repositories.MemoryValueRepository;
import com.faal.services.MemoryValueService;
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
 * Service Implementation for managing {@link MemoryValueEntity}.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MemoryValueServiceImpl implements MemoryValueService {


    private final MemoryValueRepository memoryValueRepository;

    private final MemoryValueMapper memoryValueMapper;

    @Override
    public MemoryValueDto save(MemoryValueDto memoryValueDTO) {
        log.info("Request to save MemoryValue : {}", memoryValueDTO);

        final MemoryValueEntity memoryValue = memoryValueMapper.toEntity(memoryValueDTO);

        memoryValueRepository.save(memoryValue);

        return memoryValueMapper.toDto(memoryValue);
    }

    @Override
    public Optional<MemoryValueDto> partialUpdate(MemoryValueDto memoryValueDTO) {
        log.info("Request to partially update MemoryValue : {}", memoryValueDTO);

        return memoryValueRepository
            .findById(memoryValueDTO.getId())
            .map(existingMemoryValue -> {
                memoryValueMapper.partialUpdate(existingMemoryValue, memoryValueDTO);
                return existingMemoryValue;
            })
            .map(memoryValueRepository::save)
            .map(memoryValueMapper::toDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<MemoryValueDto> findAll(Pageable pageable) {
        log.info("Request to get all memory value");
        return memoryValueRepository.findAll(pageable).map(memoryValueMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MemoryValueDto> findOne(Long id) {
        log.info("Request to get MemoryValueDto : {}", id);
        return memoryValueRepository.findById(id).map(memoryValueMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete MemoryValue : {}", id);
        memoryValueRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return memoryValueRepository.count();
    }

    @Override
    public List<AggregationAutoComplete> readMemoryValuesAutocomplete() {
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).map(memoryValueMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<MemoryValueDto> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationUpdateStart, LocalDateTime creationUpdateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String memoryAddress, String memoryAddressName, Long deviceId, Pageable pageable) {
        return memoryValueRepository.readMemoryValueByFilters(valueStart, valueEnd, creationUpdateStart, creationUpdateEnd, lastUpdateStart, lastUpdateEnd, memoryAddress, memoryAddressName, deviceId, pageable).map(memoryValueMapper::toDto);
    }

}
