package com.faal.services;

import com.faal.entities.MemoryAddressEntity;
import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.exceptions.BadRequestException;
import com.faal.mappers.MemoryAddressMapper;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.model.TopicMessage;
import com.faal.repositories.MemoryAddressRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.integration.support.MutableMessage;
import org.springframework.messaging.Message;
import org.springframework.test.context.ActiveProfiles;

import javax.ws.rs.NotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class MemoryAddressServiceTest {

    @Autowired
    private MemoryAddressService memoryAddressService;

    @SpyBean
    private MemoryAddressService memoryAddressServiceSpy;
    @MockBean
    private MemoryAddressRepository memoryAddressRepository;
    @MockBean
    private MemoryAddressMapper memoryAddressMapper;

    @Test
    void isValid_ok(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .address("address")
            .code("code")
            .name("name")
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .build();

        List<MemoryAddressDto> memoryAddressList = List.of(
            MemoryAddressDto.builder()
                .address("address1")
                .code("code1")
                .name("name1")
                .build(),
            MemoryAddressDto.builder()
                .address("address2")
                .code("code2")
                .name("name2")
                .build(),
            MemoryAddressDto.builder()
                .address("address3")
                .code("code3")
                .name("name3")
                .build()
        );

        doReturn(memoryAddressList).when(memoryAddressServiceSpy).findByDeviceId(1L);

        assertTrue(memoryAddressService.isValid(memoryAddress));
    }

    @Test
    void isValid_address_exist(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .address("address1")
            .code("code1")
            .name("name1")
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .build();

        List<MemoryAddressDto> memoryAddressList = List.of(
            MemoryAddressDto.builder()
                .address("address1")
                .code("code")
                .name("name")
                .build(),
            MemoryAddressDto.builder()
                .address("address2")
                .code("code2")
                .name("name2")
                .build(),
            MemoryAddressDto.builder()
                .address("address3")
                .code("code3")
                .name("name3")
                .build()
        );

        doReturn(memoryAddressList).when(memoryAddressServiceSpy).findByDeviceId(1L);

        assertFalse(memoryAddressService.isValid(memoryAddress));
    }

    @Test
    void isValid_code_exist(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .address("address")
            .code("code1")
            .name("name")
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .build();

        List<MemoryAddressDto> memoryAddressList = List.of(
            MemoryAddressDto.builder()
                .address("address1")
                .code("code1")
                .name("name1")
                .build(),
            MemoryAddressDto.builder()
                .address("address2")
                .code("code2")
                .name("name2")
                .build(),
            MemoryAddressDto.builder()
                .address("address3")
                .code("code3")
                .name("name3")
                .build()
        );

        doReturn(memoryAddressList).when(memoryAddressServiceSpy).findByDeviceId(1L);

        assertFalse(memoryAddressService.isValid(memoryAddress));
    }

    @Test
    void isValid_name_exist(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .address("address")
            .code("code")
            .name("name1")
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .build();

        List<MemoryAddressDto> memoryAddressList = List.of(
            MemoryAddressDto.builder()
                .address("address1")
                .code("code1")
                .name("name1")
                .build(),
            MemoryAddressDto.builder()
                .address("address2")
                .code("code2")
                .name("name2")
                .build(),
            MemoryAddressDto.builder()
                .address("address3")
                .code("code3")
                .name("name3")
                .build()
        );

        doReturn(memoryAddressList).when(memoryAddressServiceSpy).findByDeviceId(1L);

        assertFalse(memoryAddressService.isValid(memoryAddress));
    }
}
