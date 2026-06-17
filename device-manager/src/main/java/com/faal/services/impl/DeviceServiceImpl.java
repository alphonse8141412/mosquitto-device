package com.faal.services.impl;

import com.faal.entities.DeviceEntity;
import com.faal.enumerate.DeviceStatus;
import com.faal.mappers.DeviceMapper;
import com.faal.model.BrokerDto;
import com.faal.model.ProjectionModel;
import com.faal.model.DeviceDto;
import com.faal.model.TopicDto;
import com.faal.repositories.DeviceRepository;
import com.faal.services.BrokerService;
import com.faal.services.DeviceService;
import com.faal.services.MqttService;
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
 * Service Implementation for managing {@link DeviceEntity}.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;

    private final DeviceMapper deviceMapper;

    private final MqttService mqttService;

    private final BrokerService brokerService;


    @Override
    public DeviceDto save(DeviceDto deviceDTO) {
        log.info("Request to save Device : {}", deviceDTO);


        if (StringUtils.isEmpty(deviceDTO.getCode())){
            deviceDTO.setCode(""+Calendar.getInstance().getTimeInMillis());
        }

        final DeviceEntity device = deviceMapper.toEntity(deviceDTO);

        deviceRepository.save(device);

        updateMqttClient(deviceDTO.getTopicIn());

        return deviceMapper.toDto(device);
    }

    @Override
    public Optional<DeviceDto> partialUpdate(DeviceDto deviceDTO) {
        log.info("Request to partially update Device : {}", deviceDTO);

        return deviceRepository
            .findById(deviceDTO.getId())
            .map(existingDevice -> {
                existingDevice.getMemoryAddress().clear();

                deviceMapper.partialUpdate(existingDevice, deviceDTO);
                existingDevice.getMemoryAddress().forEach(memoryAddressEntity ->  memoryAddressEntity.setDevice(existingDevice));
                return existingDevice;
            })
            .map(deviceRepository::save)
            .map(topicEntity -> {
                updateMqttClient(deviceDTO.getTopicIn());
                return topicEntity;
            })
            .map(deviceMapper::toDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<DeviceDto> findAll(Pageable pageable) {
        log.info("Request to get all devices");
        return deviceRepository.findAll(pageable).map(deviceMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeviceDto> findOne(Long id) {
        log.info("Request to get DeviceDto : {}", id);
        return deviceRepository.findById(id).map(deviceMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete Device : {}", id);
        deviceRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return deviceRepository.count();
    }

    @Override
    public List<ProjectionModel> readDevicesAutocomplete(List<String> names, List<String> codes) {
        return deviceRepository.readDevicesAutocomplete(names, codes).map(deviceMapper::toDto).map(deviceMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<DeviceDto> readDevicesByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, String ipAddress, String serialAddress, String model, String producer, DeviceStatus status, String location, List<Long> memoryAddress, Long topicIn, Long topicOut, String deviceType, Pageable pageable) {
        return deviceRepository.readDevicesByFilters(name, code, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, ipAddress, serialAddress, model, producer, status, location, memoryAddress, topicIn, topicOut, deviceType, pageable).map(deviceMapper::toDto);
    }

    @Override
    public DeviceDto findByTopicName(String name) {
        return deviceRepository.findByTopicInNameOrTopicOutName(name, name).map(deviceMapper::toDto).orElse(null);
    }

    private void updateMqttClient(TopicDto topicDto){
        if (topicDto != null){
            BrokerDto brokerDto = null;
            if (topicDto.getBroker() == null){
                brokerDto = brokerService.findByTopics(List.of(topicDto.getName())).getFirst();
            }



            if (brokerDto != null){
                mqttService.updateInAndOutGoingClient(topicDto, brokerDto.getAddress());
            }
        }
    }
}
