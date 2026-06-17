package com.faal.model;


import com.faal.enumerate.Status;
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
public class BrokerDto {
    @ApiModelProperty(accessMode = ApiModelProperty.AccessMode.READ_ONLY, hidden = true)
    private Long id;
    private LocalDateTime creationDate;
    private LocalDateTime lastUpdate;
    private String name;
    private String description;
    private String address;
    private Status status;
    private List<TopicDto> topics;
    // Optional per-broker MQTT credentials
    private String username;
    private String password;
}
