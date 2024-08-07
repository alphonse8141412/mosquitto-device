package com.faal.mappers;

import com.faal.entities.BrokerEntity;
import com.faal.entities.DeviceEntity;
import com.faal.entities.DeviceMachineEntity;
import com.faal.entities.DeviceTypeEntity;
import com.faal.entities.MemoryAddressEntity;
import com.faal.model.BrokerDto;
import com.faal.model.DeviceDto;
import com.faal.model.DeviceMachineDto;
import com.faal.model.DeviceTypeDto;
import com.faal.model.MemoryAddressDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for the entity {@link MemoryAddressEntity} and its DTO {@link MemoryAddressDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface MemoryAddressMapper extends EntityMapper<MemoryAddressDto, MemoryAddressEntity> {

    @Mapping(target = "memoryAddress", source = "memoryAddress", ignore = true)
    DeviceDto deviceEntityToDeviceDto(DeviceEntity deviceEntity);

    @Mapping(target = "topics", source = "topics", ignore = true)
    BrokerDto brokerEntityToBrokerDto(BrokerEntity brokerEntity);

    @Mapping(target = "devices", source = "devices", ignore = true)
    DeviceTypeDto deviceTypeEntityToDeviceTypeDto(DeviceTypeEntity deviceTypeEntity);

    @Mapping(target = "device", source = "device", ignore = true)
    DeviceMachineDto deviceMachineEntityToDeviceMachineDto(DeviceMachineEntity deviceMachineEntity);
}
