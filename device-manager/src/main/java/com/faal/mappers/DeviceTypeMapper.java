package com.faal.mappers;

import com.faal.entities.DeviceTypeEntity;
import com.faal.model.DeviceTypeDto;
import org.mapstruct.Mapper;

/**
 * Mapper for the entity {@link DeviceTypeEntity} and its DTO {@link DeviceTypeDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface DeviceTypeMapper extends EntityMapper<DeviceTypeDto, DeviceTypeEntity> {

}
