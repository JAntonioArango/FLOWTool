package com.roda.flowtool.services;

import com.roda.flowtool.dto.EfficiencyData;

import java.time.LocalDate;
import java.util.List;

public interface IndicatorService {
    List<EfficiencyData> getEfficiencyData(List<Long> employeeIds, Long areaId, LocalDate startDate, LocalDate endDate);
}
