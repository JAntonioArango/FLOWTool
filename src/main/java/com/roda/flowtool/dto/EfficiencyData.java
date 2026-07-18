package com.roda.flowtool.dto;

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

    public EfficiencyData(String employeeName, Double totalHours, Double productiveHours) {
        this.employeeName = employeeName;
        this.totalHours = totalHours != null ? totalHours : 0.0;
        this.productiveHours = productiveHours != null ? productiveHours : 0.0;
        this.efficiency = this.totalHours > 0 ? (this.productiveHours / this.totalHours) * 100 : 0.0;
    }
}
