package com.faal.mappers;

import com.faal.entities.DeviceEntity;
import com.faal.entities.DeviceMachineEntity;
import com.faal.entities.DeviceTypeEntity;
import com.faal.model.DeviceDto;
import com.faal.model.DeviceMachineDto;
import com.faal.model.DeviceTypeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for the entity {@link DeviceTypeEntity} and its DTO {@link DeviceTypeDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface DeviceTypeMapper extends EntityMapper<DeviceTypeDto, DeviceTypeEntity> {

    @Mapping(target = "memoryAddress", source = "memoryAddress", ignore = true)
    @Mapping(target = "topicIn", source = "topicIn", ignore = true)
    @Mapping(target = "topicOut", source = "topicOut", ignore = true)
    @Mapping(target = "deviceType", source = "deviceType", ignore = true)
    DeviceDto deviceEntityToDeviceDto(DeviceEntity deviceEntity);

    @Mapping(target = "device", source = "device", ignore = true)
    DeviceMachineDto deviceMachineEntityToDeviceMachineDto(DeviceMachineEntity deviceMachineEntity);
}
