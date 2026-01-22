package com.roda.criflow.controller;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.repository.EmployeeRepository;
import com.roda.criflow.services.IndicatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/indicators")
@RequiredArgsConstructor
public class IndicatorController {

    private final IndicatorService indicatorService;
    private final EmployeeRepository employeeRepository;

    @GetMapping
    public String indicatorsPage(Model model) {
        model.addAttribute("employees", employeeRepository.findAll());
        return "indicators";
    }

    @GetMapping("/api/efficiency")
    @ResponseBody
    public List<EfficiencyData> getEfficiencyData(
            @RequestParam(required = false) List<Long> employeeIds,
            @RequestParam(required = false) Long areaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // FIX 1: Convert empty list to null for "all employees"
        List<Long> effectiveEmployeeIds = (employeeIds == null || employeeIds.isEmpty()) ? null : employeeIds;

        // Get the data
        List<EfficiencyData> data = indicatorService.getEfficiencyData(
                effectiveEmployeeIds, areaId, startDate, endDate);

        // FIX 2: Filter out entries with no data (all zeros or nulls)
        return data.stream()
                .filter(d -> d.getTotalHours() > 0 || d.getProductiveHours() > 0)
                .collect(Collectors.toList());
    }
}
