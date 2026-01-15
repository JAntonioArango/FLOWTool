package com.roda.criflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EfficiencyData {
    private String employeeName;
    private double totalHours;
    private double productiveHours;
    private double efficiency;
}
