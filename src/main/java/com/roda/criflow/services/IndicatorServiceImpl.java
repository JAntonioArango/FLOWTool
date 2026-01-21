package com.roda.criflow.services;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.repository.DailyReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IndicatorServiceImpl implements IndicatorService {

    private final DailyReportRepository dailyReportRepository;

    @Override
    public List<EfficiencyData> getEfficiencyData(List<Long> employeeIds, Long areaId, LocalDate startDate, LocalDate endDate) {
        return dailyReportRepository.findEfficiencyData(employeeIds, startDate, endDate);
    }

    @Override
    public Double getTotalHoursWorked(LocalDate startDate, LocalDate endDate) {
        return dailyReportRepository.sumHoursWorkedByDateRange(startDate, endDate);
    }
}
