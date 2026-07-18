package com.roda.flowtool.dto;

import com.roda.flowtool.types.OpPriority;
import com.roda.flowtool.types.OpState;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OpDto {
    private Long id;
    private Long userId;

    @NotNull(message = "Op Number cannot be null")
    @Min(value = 50000, message = "Op Number must be at least 50000")
    @Max(value = 200000, message = "Op Number must be at most 200000")
    private Long opNumber;

    @NotBlank(message = "Route Sheet cannot be blank")
    private String routeSheet;

    @NotBlank(message = "Product Reference cannot be blank")
    private String productReference;

    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    private Long projectMachineId;
    private OpPriority priority;

    @NotNull(message = "Op State cannot be null")
    private OpState opState;
}
