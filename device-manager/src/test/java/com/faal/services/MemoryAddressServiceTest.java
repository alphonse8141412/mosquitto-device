package com.faal.services;

import com.faal.exceptions.BadRequestHttpException;
import com.faal.mappers.MemoryAddressMapper;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;
import com.faal.repositories.MemoryAddressRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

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
    void validate_ok(){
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

        assertDoesNotThrow( () -> memoryAddressService.validate(memoryAddress, false));
    }

    @Test
    void validate_address_exist(){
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

        Exception exception = assertThrows(BadRequestHttpException.class, () -> memoryAddressService.validate(memoryAddress, false));

        assertNotNull(exception);
        assertEquals("400 memory exists", exception.getMessage());
    }

    @Test
    void validate_code_exist(){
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

        Exception exception = assertThrows(BadRequestHttpException.class, () -> memoryAddressService.validate(memoryAddress, false));

        assertNotNull(exception);
        assertEquals("400 memory exists", exception.getMessage());
    }

    @Test
    void validate_name_exist(){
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

        Exception exception = assertThrows(BadRequestHttpException.class, () -> memoryAddressService.validate(memoryAddress, false));

        assertNotNull(exception);
        assertEquals("400 memory exists", exception.getMessage());
    }

    @Test
    void validate_realtimeValuesToMaintain_ok(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .samplingRate(100)
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .realtimeValuesToMaintain(5)
            .build();

        assertDoesNotThrow(() -> memoryAddressService.validate(memoryAddress, false));
    }

    @Test
    void validate_realtimeValuesToMaintain_greater(){
        MemoryAddressDto memoryAddress = MemoryAddressDto.builder()
            .samplingRate(100)
            .device(
                DeviceDto.builder()
                    .id(1L)
                    .build()
            )
            .realtimeValuesToMaintain(100)
            .build();

        Exception exception = assertThrows(BadRequestHttpException.class, () -> memoryAddressService.validate(memoryAddress, true));

        assertNotNull(exception);
        assertEquals("400 max values retainable on memory for sampling rate 100, is 8", exception.getMessage());
    }
}
