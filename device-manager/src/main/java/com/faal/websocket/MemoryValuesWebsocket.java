package com.faal.websocket;

import com.faal.model.ProjectionModel;
import com.faal.model.MemoryValueDto;
import com.faal.model.MemoryValueSocketRequestParams;
import com.faal.services.MemoryValueService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Controller
@Slf4j
public class MemoryValuesWebsocket {

    @Autowired
    private Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics;

    @Autowired
    MemoryValueService memoryValueService;

    @MessageMapping("/device-values")
    @SendTo("/topic/device-values")
    public Map<String, Map<String, Object>> getDeviceMemoryRealtimeValues(MemoryValueSocketRequestParams params){

        log.info("requested realtime memories {} values", params);
        Map<String, Map<String, Object>> result = new HashMap<>();

        AtomicReference<String> currentCode = new AtomicReference<>("");
        Stream.ofNullable(params.getMemoryAddressCodes())
            .flatMap(Collection::stream)
            .peek(currentCode::set)
            .map(code -> memoryValueService.generateRealtimeValues(code, params, realtimeMemoryValueFromTopics))
            .filter(Objects::nonNull)
            .forEach(map -> result.put(currentCode.get(), map));

        return result;
    }

    @MessageMapping("/device-saved-values")
    @SendTo("/topic/device-saved-values")
    public Map<String, List<ProjectionModel>> getDeviceSavedMemoryRealtimeValues(MemoryValueSocketRequestParams params){

        log.info("requested saved memories {} values", params);

        return memoryValueService.readMemoryValuesAutocomplete(params.getStartDateStart(), null, params.getMemoryAddressCodes(), null, null, params.getDeviceId())
                .stream()
                .parallel()
                .sorted(Comparator.comparing(ProjectionModel::getCreationDate))
                .collect(Collectors.groupingBy(ProjectionModel::getCode))
            .entrySet()
            .stream()
            .parallel()
            .peek(entry -> entry.setValue(entry.getValue().reversed()))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @MessageMapping("/device-current-value")
    @SendTo("/topic/device-current-value")
    public Map<String, MemoryValueDto> getDeviceCurrentMemoryRealtimeValues(MemoryValueSocketRequestParams params){

        log.info("requested get current memories {} values", params);

        return Stream.ofNullable(params.getMemoryAddressCodes())
            .flatMap(Collection::stream)
            .map(code -> memoryValueService.getRealtimeCurrentValue(code, realtimeMemoryValueFromTopics))
            .filter(stringMemoryValueDtoMap -> !stringMemoryValueDtoMap.isEmpty())
            .map(Map::entrySet)
            .flatMap(Collection::stream)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
