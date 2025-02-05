package com.faal.services.impl;

import com.faal.entities.MemoryValueEntity;
import com.faal.mappers.MemoryValueMapper;
import com.faal.model.ProjectionModel;
import com.faal.model.MemoryValueDto;
import com.faal.model.MemoryValueSocketRequestParams;
import com.faal.repositories.MemoryValueRepository;
import com.faal.services.MemoryValueService;
import com.faal.services.UtilsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
    public List<ProjectionModel> readMemoryValuesAutocomplete(LocalDateTime creationStart, LocalDateTime creationEnd, List<String> memoryAddressCode,List<String> memoryAddressId,  List<String> memoryAddressName, Long deviceId) {
        return readMemoryValueByFilters(null, null, creationStart, creationEnd, null, null, memoryAddressCode, memoryAddressId, memoryAddressName, deviceId, Pageable.ofSize(Integer.MAX_VALUE)).map(memoryValueMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<MemoryValueDto> readMemoryValueByFilters(Double valueStart, Double valueEnd, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> memoryAddressCode, List<String> memoryAddressId, List<String> memoryAddressName, Long deviceId, Pageable pageable) {
        return memoryValueRepository.readMemoryValueByFilters(valueStart, valueEnd, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, memoryAddressCode, memoryAddressId, memoryAddressName, deviceId, pageable).map(memoryValueMapper::toDto);
    }

    @Override
    public Map<String, Object> generateRealtimeValues(String code, MemoryValueSocketRequestParams params, Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics) {
        CircularFifoQueue<MemoryValueDto> savedQueues = realtimeMemoryValueFromTopics.get(code);

        if (savedQueues == null)
            return null;

        Set<String> valuesList = new LinkedHashSet<>();
        Map.Entry<String, Set<String>> values = Map.entry("values", valuesList);

        Set<LocalDateTime> timesList = new LinkedHashSet<>();
        Map.Entry<String, Set<LocalDateTime>> times = Map.entry("times", timesList);

        savedQueues
            .stream()
            .filter(memoryValueDto -> params.getStartDateStart() == null || memoryValueDto.getCreationDate().isAfter(params.getStartDateStart()))
            .forEach(memoryValueDto -> {
                valuesList.add(memoryValueDto.getValue());
                timesList.add(memoryValueDto.getCreationDate());
            });

        return Map.ofEntries(values, times);
    }

    @Override
    public Map<String, MemoryValueDto> getRealtimeCurrentValue(String code, Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics) {
        CircularFifoQueue<MemoryValueDto> values = realtimeMemoryValueFromTopics.get(code);

        if (values != null && !values.isEmpty()){
            return Map.of(code, values.get(values.size() -1));
        }
        return Map.of();
    }
}
