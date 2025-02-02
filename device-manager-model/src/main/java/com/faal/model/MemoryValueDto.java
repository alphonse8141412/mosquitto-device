package com.faal.model;

import io.swagger.annotations.ApiModelProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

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
public class MemoryValueDto {

    @ApiModelProperty(accessMode = ApiModelProperty.AccessMode.READ_ONLY, hidden = true)
    private Long id;
    private LocalDateTime creationDate;
    private LocalDateTime lastUpdate;
    private String value;
    private MemoryAddressDto memoryAddress;
}
