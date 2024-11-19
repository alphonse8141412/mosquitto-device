package com.faal.model;

import com.faal.enumerate.Status;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * @author ibrahima.fall
 */

@Builder
@Getter
@Setter
public class AggregationAutoComplete {

    Long id;
    String code;
    String name;
    Status status;
    Object type;
    String address;
}
