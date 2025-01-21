package com.faal.services.impl;

import com.faal.entities.BrokerEntity;
import com.faal.entities.DeviceEntity;
import com.faal.mappers.BrokerMapper;
import com.faal.model.ProjectionModel;
import com.faal.model.BrokerDto;
import com.faal.repositories.BrokerRepository;
import com.faal.services.BrokerService;
import com.faal.services.MqttService;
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
 * Service Implementation for managing {@link DeviceEntity}.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class BrokerServiceImpl implements BrokerService {


    private final BrokerRepository brokerRepository;

    private final BrokerMapper brokerMapper;

    private final MqttService mqttService;

    @Override
    public BrokerDto save(BrokerDto brokerDTO) {
        log.info("Request to save Broker : {}", brokerDTO);

        final BrokerEntity broker = brokerMapper.toEntity(brokerDTO);

        if (!broker.getTopics().isEmpty()){
            broker.getTopics().forEach(topicEntity -> topicEntity.setBroker(broker));
        }

        brokerRepository.save(broker);

        broker.getTopics().forEach(topic -> topic.setBroker(broker));
        return brokerMapper.toDto(broker);
    }

    @Override
    public Optional<BrokerDto> partialUpdate(BrokerDto brokerDTO) {
        log.info("Request to partially update Broker : {}", brokerDTO);

        return brokerRepository
            .findById(brokerDTO.getId())
            .map(existingBroker -> {
                brokerMapper.partialUpdate(existingBroker, brokerDTO);
                existingBroker.getTopics().forEach(topic -> topic.setBroker(existingBroker));
                log.info("Request to partially update BrokerEntity : {}", existingBroker);
                return existingBroker;
            })
            .map(brokerRepository::save)
            .map(brokerMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrokerDto> findAll(Pageable pageable) {
        log.info("Request to get all brokers");
        return brokerRepository.findAll(pageable).map(brokerMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BrokerDto> findOne(Long id) {
        log.info("Request to get BrokerDto : {}", id);
        return brokerRepository.findById(id).map(brokerMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete Broker : {}", id);
        brokerRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return brokerRepository.count();
    }

    @Override
    public List<ProjectionModel> readBrokersAutocomplete() {
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).map(brokerMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<BrokerDto> readBrokersByFilters(String name, String code, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<String> topics, Pageable pageable) {
        return brokerRepository.readBrokersByFilters(name, code, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, topics, pageable).map(brokerMapper::toDto);
    }

    @Override
    public List<BrokerDto> findByTopics(List<String> topics) {
        return brokerRepository.readBrokersByFilters(null, null, null, null, null, null, topics, Pageable.ofSize(1)).map(brokerMapper::toDto).getContent();
    }

    @Override
    public List<BrokerDto> getAll(){
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).getContent();
    }
}
