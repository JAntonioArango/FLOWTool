package com.roda.criflow.dto;

import com.roda.criflow.types.OpPriority;
import com.roda.criflow.types.OpState;
import lombok.Data;

@Data
public class OpDto {
    private Long id;
    private Long userId;
    private Long opNumber;
    private String routeSheet;
    private String productReference;
    private Integer quantity;
    private Long projectMachineId;
    private OpPriority priority;
    private OpState opState;
}
