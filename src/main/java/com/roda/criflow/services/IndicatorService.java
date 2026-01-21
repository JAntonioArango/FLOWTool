package com.roda.criflow.services;

import com.roda.criflow.dto.EfficiencyData;

import java.time.LocalDate;
import java.util.List;

public interface IndicatorService {
    List<EfficiencyData> getEfficiencyData(List<Long> employeeIds, Long areaId, LocalDate startDate, LocalDate endDate);
    Double getTotalHoursWorked(LocalDate startDate, LocalDate endDate);
}
