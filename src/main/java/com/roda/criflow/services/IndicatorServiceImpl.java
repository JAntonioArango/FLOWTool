package com.roda.criflow.services;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.repository.DailyReportRepository;
import com.roda.criflow.repository.IndicatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IndicatorServiceImpl implements IndicatorService {

    private final DailyReportRepository dailyReportRepository;

    @Override
    public List<EfficiencyData> getEfficiencyData(List<Long> employeeIds, Long areaId,
                                                  LocalDate startDate, LocalDate endDate) {
        // Pass null if employeeIds is empty to get all employees
        List<Long> effectiveIds = (employeeIds == null || employeeIds.isEmpty()) ? null : employeeIds;
        return dailyReportRepository.findEfficiencyData(effectiveIds, startDate, endDate);
    }
}