package com.faal.model;

import com.faal.enumerate.DeviceStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author ibrahima.fall
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DeviceDto {

    @ApiModelProperty(accessMode = ApiModelProperty.AccessMode.READ_ONLY, hidden = true)
    private Long id;
    private LocalDateTime creationDate;
    private LocalDateTime lastUpdate;
    private String name;
    private String code;
    private String description;
    private String ipAddress;
    private String serialAddress;
    private String model;
    private String producer;
    private DeviceStatus status;
    private String location;
    private List<MemoryAddressDto> memoryAddress;
    private TopicDto topicIn;
    private TopicDto topicOut;
    private DeviceTypeDto deviceType;
    private List<DeviceMachineDto> machines;
}

