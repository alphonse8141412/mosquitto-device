package com.faal.mock;



import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;

public class CreateMemoryAddress {

    public static List<MemoryAddressDto> getMemoryAddress(){
        List<MemoryAddressDto> memoryAddressDtos = new ArrayList<>();

        memoryAddressDtos.addAll(generatePressure());

        memoryAddressDtos.addAll(generateTemperature());

        return memoryAddressDtos;
    }

    public static List<MemoryAddressDto> generatePressure(){
        return new java.util.ArrayList<>(LongStream.range(1, 500)
            .mapToObj(index -> MemoryAddressDto.builder().id(index).lastUpdate(LocalDateTime.now()).creationDate(LocalDateTime.now()).name("pressure".concat(String.valueOf(index))).description("pressure".concat(String.valueOf(index))).code(String.valueOf(index)).device(DeviceDto.builder().id(7L).build()).address(String.valueOf(index)).autoSave(true).savingCron("0/1 * * ? * *").build())
            .toList());
    }

    public static List<MemoryAddressDto> generateTemperature(){
        return LongStream.range(501,1001)
            .mapToObj(index -> MemoryAddressDto.builder().id(index).lastUpdate(LocalDateTime.now()).creationDate(LocalDateTime.now()).name("temperature".concat(String.valueOf(index))).description("temperature".concat(String.valueOf(index))).code(String.valueOf(index)).device(DeviceDto.builder().id(1L).build()).address(String.valueOf(index)).autoSave(true).savingCron("0/1 * * ? * *").build())
            .toList();
    }
}
