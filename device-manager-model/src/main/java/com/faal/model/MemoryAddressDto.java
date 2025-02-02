package com.faal.model;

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
public class MemoryAddressDto {

    @ApiModelProperty(accessMode = ApiModelProperty.AccessMode.READ_ONLY, hidden = true)
    private Long id;
    private LocalDateTime creationDate;
    private LocalDateTime lastUpdate;
    private String name;
    private String code;
    private String address;
    private String description;
    private boolean autoSave;
    private String savingCron;
    private Integer samplingRate;
    private Integer realtimeValuesToMaintain;//number of value to maintain for this the memory realtime map values
    private String unitOfMeasurement;
    private DeviceDto device;
    private List<MemoryValueDto> memoryValues;
}
