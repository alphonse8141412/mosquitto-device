package com.faal.services;

import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.exceptions.BadRequestException;
import com.faal.model.MemoryAddressDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.model.TopicMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.mapping.Any;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.integration.support.MutableMessage;
import org.springframework.messaging.Message;
import org.springframework.test.context.ActiveProfiles;

import javax.ws.rs.NotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class MqttServiceTest {

    @Autowired
    private MqttService mqttService;
    @MockBean
    private TopicService topicService;
    @MockBean
    private MemoryAddressService memoryAddressService;

    @MockBean
    private MemoryValueService memoryValueService;
    @Test
    void readMessage_not_existing_topic_on_header(){
        byte[] payload = "temp:1234".getBytes();
        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        RuntimeException result =  assertThrows(RuntimeException.class, () -> mqttService.readMessage(message));

        assertTrue(result instanceof BadRequestException);
        assertEquals(result.getMessage(), "no topic name in message header");
    }

    @Test
    void readMessage_no_memoryId_on_header(){
        byte[] payload = "temp:1234".getBytes();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        Message<Object> message = new MutableMessage<>(payload, header);

        RuntimeException result =  assertThrows(RuntimeException.class, () -> mqttService.readMessage(message));

        assertTrue(result instanceof BadRequestException);
        assertEquals( "no memory code in message header for existing topic test", result.getMessage());
    }

    @Test
    void readMessage_not_existing_topic_in_db(){
        byte[] payload = "temp:1234".getBytes();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        Message<Object> message = new MutableMessage<>(payload, header);

        when(topicService.findByName("temperature")).thenReturn(Optional.empty());

        RuntimeException result =  assertThrows(RuntimeException.class, () -> mqttService.readMessage(message));

        assertTrue(result instanceof NotFoundException);
        assertEquals(result.getMessage(), "no existing topic test");
    }

    @Test
    void readMessage_empty_payload(){
        byte[] payload = "".getBytes();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));

        RuntimeException result =  assertThrows(RuntimeException.class, () -> mqttService.readMessage(message));

        assertTrue(result instanceof BadRequestException);
        assertEquals("error converting payload from topic test", result.getMessage());

    }

    @Test
    void readMessage_no_address_memory_found_from_memory_code() throws JsonProcessingException {
        byte[] payload = new ObjectMapper().writeValueAsString(TopicMessage.builder().build()).getBytes();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));
        when(memoryAddressService.findByCode("12")).thenReturn(Optional.empty());

        RuntimeException result =  assertThrows(RuntimeException.class, () -> mqttService.readMessage(message));

        assertTrue(result instanceof NotFoundException);
        assertEquals("no memory address found for memory code 12", result.getMessage());

    }

    @Test
    void readMessage_json_payload() throws JsonProcessingException {
        String payload = new ObjectMapper().writeValueAsString(TopicMessage.builder()
                .value(2D)
            .build());

        MemoryAddressDto memoryAddressDto = MemoryAddressDto.builder().build();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));
        when(memoryAddressService.findByCode("12")).thenReturn(Optional.of(memoryAddressDto));

        mqttService.readMessage(message);

        verify(memoryValueService).save(any(MemoryValueDto.class));
    }

    @Test
    void readMessage_save() throws JsonProcessingException {
        byte[] payload = new ObjectMapper().writeValueAsString(TopicMessage.builder()
            .value(2D)
            .build()).getBytes();

        MemoryAddressDto memoryAddressDto = MemoryAddressDto.builder().build();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));
        when(memoryAddressService.findByCode("12")).thenReturn(Optional.of(memoryAddressDto));

        mqttService.readMessage(message);

        verify(memoryValueService).save(any(MemoryValueDto.class));
    }
}
