package com.faal.model;

import com.faal.enumerate.Status;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 *
 * @author ibrahima.fall
 */

@Builder
@Getter
@Setter
public class ProjectionModel {

    Long id;
    String code;
    String name;
    Status status;
    Object type;
    String address;
    Double value;
    LocalDateTime creationDate;
}
