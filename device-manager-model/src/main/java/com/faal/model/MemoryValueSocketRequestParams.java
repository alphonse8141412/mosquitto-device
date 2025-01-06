package com.faal.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MemoryValueSocketRequestParams {
    LocalDateTime startDateStart;
    LocalDateTime startDateEnd;
    List<String> memoryAddressCodes;
    List<String> memoryAddressNames;
    Long deviceId;
}
