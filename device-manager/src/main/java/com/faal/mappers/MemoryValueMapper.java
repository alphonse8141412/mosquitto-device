package com.faal.mappers;

import com.faal.entities.DeviceEntity;
import com.faal.entities.MemoryValueEntity;
import com.faal.model.ProjectionModel;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryValueDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for the entity {@link MemoryValueEntity} and its DTO {@link MemoryValueDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface MemoryValueMapper extends EntityMapper<MemoryValueDto, MemoryValueEntity> {

    @Mapping(source = "memoryAddress.code", target = "code")
    ProjectionModel toAggregationAutoComplete(MemoryValueDto dto);

    @Mapping(target = "memoryAddress", source = "memoryAddress", ignore = true)
    @Mapping(target = "deviceType", source = "deviceType", ignore = true)
    @Mapping(target = "topicIn", source = "deviceType", ignore = true)
    @Mapping(target = "topicOut", source = "deviceType", ignore = true)
    DeviceDto deviceEntityToDeviceDto(DeviceEntity deviceEntity);

}
