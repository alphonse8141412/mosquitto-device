package com.faal.services.impl;

import com.faal.entities.MemoryAddressEntity;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.mappers.MemoryAddressMapper;
import com.faal.model.ProjectionModel;
import com.faal.model.MemoryAddressDto;
import com.faal.repositories.MemoryAddressRepository;
import com.faal.scheduler.Job;
import com.faal.services.MemoryAddressService;
import com.faal.services.SchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Value;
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

    private static final String GROUP_ID = "DEVICE_VALUE_SAVING";

    private final MemoryAddressRepository memoryAddressRepository;

    private final MemoryAddressMapper memoryAddressMapper;

    private final SchedulerService schedulerService;

    @Value("${maxRealtimeValuesToMaintain}")
    private int maxRealtimeValuesToMaintain;

    @Override
    public MemoryAddressDto save(MemoryAddressDto memoryAddressDTO) throws SchedulerException {
        log.info("Request to save memoryAddress : {}", memoryAddressDTO);

        if (StringUtils.isEmpty(memoryAddressDTO.getCode())){
            memoryAddressDTO.setCode(""+ Calendar.getInstance().getTimeInMillis());
        }

        final MemoryAddressEntity memoryAddress = memoryAddressMapper.toEntity(memoryAddressDTO);

        memoryAddressRepository.save(memoryAddress);

        scheduleValueSaving(memoryAddressDTO);

        return memoryAddressMapper.toDto(memoryAddress);
    }

    @Override
    public Optional<MemoryAddressDto> partialUpdate(MemoryAddressDto memoryAddressDTO) throws SchedulerException {
        log.info("Request to partially update memoryAddress : {}", memoryAddressDTO);

        Optional<MemoryAddressDto> memoryAddressDto = memoryAddressRepository
            .findById(memoryAddressDTO.getId())
            .map(existingMemoryAddress -> {
                memoryAddressMapper.partialUpdate(existingMemoryAddress, memoryAddressDTO);
                return existingMemoryAddress;
            })
            .map(memoryAddressRepository::save)
            .map(memoryAddressMapper::toDto);

        scheduleValueSaving(memoryAddressDTO);

        return memoryAddressDto;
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
    public List<ProjectionModel> readMemoryAddresssAutocomplete() {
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
    public void validate(MemoryAddressDto ma, boolean isUpdate) {

         if (!isUpdate && findByDeviceId(ma.getDevice().getId())
                .stream()
                .parallel()
                .anyMatch(memoryAddressDto ->
                    StringUtils.isNotEmpty(ma.getCode()) && ma.getCode().equals(memoryAddressDto.getCode()) ||
                    StringUtils.isNotEmpty(ma.getName()) &&  ma.getName().equals(memoryAddressDto.getName()) ||
                    StringUtils.isNotEmpty(ma.getAddress()) && ma.getAddress().equals(memoryAddressDto.getAddress())
         )){
             throw new BadRequestHttpException("memory exists");
         }

         if (ma.getSamplingRate()!= null && ma.getRealtimeValuesToMaintain() != null &&
             ma.getRealtimeValuesToMaintain() * 60000 / ma.getSamplingRate() > maxRealtimeValuesToMaintain){
             throw new BadRequestHttpException(String.format("max values retainable on memory for sampling rate %s, is %s minutes", ma.getSamplingRate(), (int) (maxRealtimeValuesToMaintain / 60000d * ma.getSamplingRate())));
         }
    }

    private void scheduleValueSaving(MemoryAddressDto memoryAddressDto) throws SchedulerException {

        if (StringUtils.isEmpty(memoryAddressDto.getCode())){
            log.error("impossible to schedule saving of memory address with name {}, code in empty or null", memoryAddressDto.getName());
            return;
        }

        if (memoryAddressDto.isAutoSave()){
            if (schedulerService.isJobExists(GROUP_ID, memoryAddressDto.getCode())){
                if (StringUtils.isEmpty(memoryAddressDto.getSavingCron())){
                    schedulerService.deleteJob(GROUP_ID, memoryAddressDto.getCode());
                }else {
                    schedulerService.updateScheduledJob(GROUP_ID, Job.class,memoryAddressDto.getCode(), memoryAddressDto.getSavingCron());
                }

            }else {
                schedulerService.scheduleJob(GROUP_ID, Job.class, memoryAddressDto.getCode(), memoryAddressDto.getSavingCron());
            }
        }else if(schedulerService.isJobExists(GROUP_ID, memoryAddressDto.getCode())) {
            if (StringUtils.isEmpty(memoryAddressDto.getSavingCron())){
                schedulerService.deleteJob(GROUP_ID, memoryAddressDto.getCode());
            }else {
                schedulerService.unscheduleJob(GROUP_ID, memoryAddressDto.getCode());
            }
        }
    }
}
