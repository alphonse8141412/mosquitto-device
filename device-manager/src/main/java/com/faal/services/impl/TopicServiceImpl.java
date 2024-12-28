package com.faal.services.impl;

import com.faal.entities.TopicEntity;
import com.faal.enumerate.Status;
import com.faal.mappers.TopicMapper;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.TopicDto;
import com.faal.repositories.TopicRepository;
import com.faal.services.MqttService;
import com.faal.services.TopicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service Implementation for managing {@link TopicEntity}.
 */
@Service
@Transactional
@Slf4j
public class TopicServiceImpl implements TopicService {


    private final TopicRepository topicRepository;

    private final TopicMapper topicMapper;

    private final MqttService mqttService;

    public TopicServiceImpl(TopicRepository topicRepository, TopicMapper topicMapper, @Lazy MqttService mqttService) {
        this.topicRepository = topicRepository;
        this.topicMapper = topicMapper;
        this.mqttService = mqttService;
    }

    @Override
    public TopicDto save(TopicDto topicDTO) {
        log.info("Request to save Topic : {}", topicDTO);

        final TopicEntity topic = topicMapper.toEntity(topicDTO);
        topic.setStatus(Status.ACTIVATED);

        topicRepository.save(topic);

        if (topicDTO.getBroker() != null){
            mqttService.updateInAndOutGoingClient(topicDTO, topicDTO.getBroker().getAddress());
        }

        return topicMapper.toDto(topic);
    }

    @Override
    public Optional<TopicDto> partialUpdate(TopicDto topicDTO) {
        log.info("Request to partially update Topic : {}", topicDTO);

        return topicRepository
            .findById(topicDTO.getId())
            .map(existingTopic -> {
                topicMapper.partialUpdate(existingTopic, topicDTO);
                return existingTopic;
            })
            .map(topicRepository::save)
            .map(topicEntity -> {
                if (topicDTO.getBroker() != null){
                    mqttService.updateInAndOutGoingClient(topicDTO, topicDTO.getBroker().getAddress());
                }
                return topicEntity;
            })
            .map(topicMapper::toDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<TopicDto> findAll(Pageable pageable) {
        log.info("Request to get all topic");
        return topicRepository.findAll(pageable).map(topicMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TopicDto> findOne(Long id) {
        log.info("Request to get TopicDto : {}", id);
        return topicRepository.findById(id).map(topicMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.info("Request to delete Topic : {}", id);
        topicRepository.deleteById(id);
    }

    @Override
    public Long count() {
        return topicRepository.count();
    }

    @Override
    public List<AggregationAutoComplete> readTopicsAutocomplete() {
        return findAll(Pageable.ofSize(Integer.MAX_VALUE)).map(topicMapper::toAggregationAutoComplete).getContent();
    }

    @Override
    public Page<TopicDto> readTopicsByFilters(String name, LocalDateTime creationDateStart, LocalDateTime creationDateEnd, LocalDateTime lastUpdateStart, LocalDateTime lastUpdateEnd, List<Long> brokers, Pageable pageable) {
        return topicRepository.readTopicsByFilters(name, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, brokers, pageable).map(topicMapper::toDto);
    }

    @Override
    public Optional<TopicDto> findByName(String name) {
        return topicRepository.findByName(name).map(topicMapper::toDto);
    }

    @Override
    public Optional<TopicDto> findByDeviceId(Long deviceId) {
        return null; //topicRepository.findByDeviceId(deviceId).map(topicMapper::toDto);
    }
}
