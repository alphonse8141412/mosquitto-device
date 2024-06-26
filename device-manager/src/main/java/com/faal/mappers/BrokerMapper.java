package com.faal.mappers;

import com.faal.entities.BrokerEntity;
import com.faal.entities.TopicEntity;
import com.faal.model.BrokerDto;
import com.faal.model.TopicDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for the entity {@link BrokerEntity} and its DTO {@link BrokerDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface BrokerMapper extends EntityMapper<BrokerDto, BrokerEntity> {

    @Mapping(target = "broker", source = "broker", ignore = true)
    TopicDto topicEntityToTopicDto(TopicEntity topicEntity);
}
