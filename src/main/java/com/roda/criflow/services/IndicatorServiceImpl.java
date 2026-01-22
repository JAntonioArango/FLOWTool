package com.roda.criflow.services;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.repository.ActivityRepository;
import com.roda.criflow.repository.DailyReportRepository;
import com.roda.criflow.repository.IndicatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IndicatorServiceImpl implements IndicatorService {

    private final ActivityRepository activityRepository; // Changed from DailyReportRepository

    @Override
    public List<EfficiencyData> getEfficiencyData(List<Long> employeeIds, Long areaId,
                                                  LocalDate startDate, LocalDate endDate) {
        // Note: areaId parameter is ignored since employees are not linked to areas
        if (employeeIds != null && !employeeIds.isEmpty()) {
            return activityRepository.findEfficiencyDataByEmployees(
                    employeeIds, startDate, endDate
            );
        } else {
            return activityRepository.findEfficiencyData(null, startDate, endDate);
        }
    }
}