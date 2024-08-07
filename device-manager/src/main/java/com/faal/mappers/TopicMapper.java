package com.faal.mappers;

import com.faal.entities.BrokerEntity;
import com.faal.entities.TopicEntity;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.BrokerDto;
import com.faal.model.TopicDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for the entity {@link TopicEntity} and its DTO {@link TopicDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface TopicMapper extends EntityMapper<TopicDto, TopicEntity> {

    @Mapping(source = "topics", target = "topics", ignore = true)
    BrokerDto brokerEntityToBrokerDto(BrokerEntity brokerEntity);
}
