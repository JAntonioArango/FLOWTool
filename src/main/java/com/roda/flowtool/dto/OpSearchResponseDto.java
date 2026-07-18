package com.roda.flowtool.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpSearchResponseDto {
    private Long id;
    private String opNumber;
    private String productReference;
    private Integer quantity;
    private Long projectMachineId;
    private String projectMachineName;
}
