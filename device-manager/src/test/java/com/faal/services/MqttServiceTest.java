package com.faal.services;

import com.faal.enumerate.Status;
import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.enumerate.TopicType;
import com.faal.exceptions.BadRequestException;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.model.TopicMessage;
import com.faal.scheduler.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.mqttv5.client.IMqttClient;
import org.hibernate.mapping.Any;
import org.junit.jupiter.api.Test;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.context.IntegrationFlowContext;
import org.springframework.integration.dsl.context.StandardIntegrationFlowContext;
import org.springframework.integration.support.MutableMessage;
import org.springframework.messaging.Message;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

import javax.ws.rs.NotFoundException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
public class MqttServiceTest {

    @Autowired
    private MqttService mqttService;
    @SpyBean
    private MqttService mqttServiceSpy;
    @MockBean
    private TopicService topicService;
    @MockBean
    private MemoryAddressService memoryAddressService;
    @MockBean
    SchedulerService schedulerService;
    @MockBean
    private MemoryValueService memoryValueService;
    @MockBean
    private DeviceService deviceService;
    @SpyBean
    private IntegrationFlowContext flowContext;

    private WebApplicationContext applicationContext;

    @Test
    void readMessage_not_existing_topic_on_header(){
        byte[] payload = "temp:1234".getBytes();
        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        mqttService.readMessage(message);

        verify(topicService, times(0)).findByName(anyString());
    }

    @Test
    void readMessage_no_memoryId_on_header(){
        byte[] payload = "temp:1234".getBytes();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        Message<Object> message = new MutableMessage<>(payload, header);

        mqttService.readMessage(message);

        verify(topicService, times(0)).findByName(anyString());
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
    void readMessage_json_payload_save_value() throws JsonProcessingException, SchedulerException {
        String payload = new ObjectMapper().writeValueAsString(TopicMessage.builder()
                .value(2D)
            .build());

        MemoryAddressDto memoryAddressDto = MemoryAddressDto.builder()
                .device(DeviceDto.builder()
                        .topicOut(TopicDto.builder().build())
                        .build())
                .code("code")
                .autoSave(true)
                .build();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        MemoryValueDto memoryValue = MemoryValueDto.builder()
                .memoryAddress(memoryAddressDto)
                .creationDate(LocalDateTime.now())
                .lastUpdate(LocalDateTime.now())
                .build();

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));
        when(memoryAddressService.findByCode("12")).thenReturn(Optional.of(memoryAddressDto));
        when(memoryValueService.save(any())).thenReturn(memoryValue);
        doNothing().when(mqttServiceSpy).rePublishMessage(any(), any(), any());
        when(schedulerService.getJobMapValue(eq(Constants.DEVICE_VALUE_SAVING), eq(memoryAddressDto.getCode()), eq(Constants.SAVE))).thenReturn(true);
        mqttServiceSpy.readMessage(message);

        verify(memoryValueService).save(any(MemoryValueDto.class));
    }

    @Test
    void readMessage_save() throws JsonProcessingException, SchedulerException {
        byte[] payload = new ObjectMapper().writeValueAsString(TopicMessage.builder()
            .value(2D)
            .build()).getBytes();

        MemoryAddressDto memoryAddressDto = MemoryAddressDto.builder()
                .device(DeviceDto.builder()
                        .topicOut(TopicDto.builder()
                                .name("name")
                                .build())
                        .build())
                .code("code")
                .autoSave(true)
                .build();

        MemoryValueDto memoryValue = MemoryValueDto.builder()
                .memoryAddress(memoryAddressDto)
                .creationDate(LocalDateTime.now())
                .lastUpdate(LocalDateTime.now())
                .build();

        Map<String, Object> header = new HashMap<>();
        header.put(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), "test");
        header.put(TopicMessageCustomHeaders.MEMORY_CODE.getValue(), "12");
        Message<Object> message = new MutableMessage<>(payload, header);

        TopicDto topicDto = TopicDto.builder().build();

        when(topicService.findByName("test")).thenReturn(Optional.of(topicDto));
        when(memoryAddressService.findByCode("12")).thenReturn(Optional.of(memoryAddressDto));
        when(memoryValueService.save(any())).thenReturn(memoryValue);
        doNothing().when(mqttServiceSpy).rePublishMessage(any(), any(), any());
        when(schedulerService.getJobMapValue(Constants.DEVICE_VALUE_SAVING, memoryAddressDto.getCode(), Constants.SAVE)).thenReturn(true);

        mqttServiceSpy.readMessage(message);

        verify(memoryValueService).save(any(MemoryValueDto.class));
    }

    //@Test
    void initClient_connect_new_activated_client_connection_fail(){
        TopicDto topic = TopicDto.builder()
                .name("name")
                .status(Status.ACTIVATED)
                .build();
        String brokerAddress = "broker";

        Exception exception = assertThrows(RuntimeException.class, () -> mqttService.initClient(topic, brokerAddress));

        assertEquals("connection failed for client name", exception.getMessage());
    }

    @Test
    void initClient_connect_updated_activated_client(){
        TopicDto topic = TopicDto.builder()
                .name("name")
                .status(Status.DEACTIVATED)
                .build();
        String brokerAddress = "broker";

        assertDoesNotThrow(() -> mqttService.initClient(topic, brokerAddress));
    }

    @Test
    void initIntegrationFlowContext_updated_deactivated_client(){
        TopicDto topic = TopicDto.builder()
                .name("name")
                .status(Status.DEACTIVATED)
                .build();

        String brokerAddress = "broker";

        assertDoesNotThrow(() -> mqttService.initIntegrationFlowContext(topic, brokerAddress));
    }

    @Test
    void initIntegrationFlowContext_updated_activated_client(){
        TopicDto topic = TopicDto.builder()
                .name("name")
                .status(Status.ACTIVATED)
                .build();

        String brokerAddress = "broker";

        StandardIntegrationFlowContext.StandardIntegrationFlowRegistrationBuilder integrationFlowRegistrationBuilder = mock(StandardIntegrationFlowContext.StandardIntegrationFlowRegistrationBuilder.class);

        doReturn(integrationFlowRegistrationBuilder).when(flowContext).registration(any());
        when(integrationFlowRegistrationBuilder.autoStartup(true)).thenReturn(integrationFlowRegistrationBuilder);
        when(integrationFlowRegistrationBuilder.id(anyString())).thenReturn(integrationFlowRegistrationBuilder);

        mqttService.initIntegrationFlowContext(topic, brokerAddress);

        verify(flowContext, atLeastOnce()).registration(any());
    }

    @Test
    void updateInAndOutGoingClient_outoingTopic(){
        TopicDto topicDto = TopicDto.builder()
                .name("test")
                .type(TopicType.IN)
                .build();

        TopicDto topicOut = TopicDto.builder()
                .name("testOut")
                .type(TopicType.OUT)
                .build();

        DeviceDto deviceDto = DeviceDto.builder()
                .topicIn(topicDto)
                .topicOut(topicOut)
                .build();

        when(deviceService.findByTopicName(topicOut.getName())).thenReturn(deviceDto);

        mqttService.updateInAndOutGoingClient(topicOut, "address");

        verify(deviceService, times(0)).findByTopicName(topicDto.getName());
        verify(deviceService).findByTopicName(topicOut.getName());
    }

    @Test
    void updateInAndOutGoingClient_ingoingTopic(){
        TopicDto topicDto = TopicDto.builder()
                .name("testIn")
                .type(TopicType.IN)
                .build();

        TopicDto topicOut = TopicDto.builder()
                .name("test")
                .type(TopicType.OUT)
                .build();

        DeviceDto deviceDto = DeviceDto.builder()
                .topicIn(topicDto)
                .topicOut(topicOut)
                .build();

        when(deviceService.findByTopicName(topicDto.getName())).thenReturn(deviceDto);

        mqttService.updateInAndOutGoingClient(topicDto, "address");

        verify(deviceService,times(0)).findByTopicName(topicOut.getName());
        verify(deviceService).findByTopicName(topicDto.getName());
    }
}
