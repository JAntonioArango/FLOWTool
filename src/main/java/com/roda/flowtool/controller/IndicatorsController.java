package com.roda.flowtool.controller;

import com.roda.flowtool.dto.EfficiencyData;
import com.roda.flowtool.entities.Employee;
import com.roda.flowtool.repository.EmployeeRepository;
import com.roda.flowtool.services.IndicatorService;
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
public class IndicatorsController {
    private final EmployeeRepository employeeRepository;
    private final IndicatorService indicatorService;

    public IndicatorsController(EmployeeRepository employeeRepository, IndicatorService indicatorService) {
        this.employeeRepository = employeeRepository;
        this.indicatorService = indicatorService;
    }

    @GetMapping
    public String getIndicators(@RequestParam(name = "employeeId", required = false) Long employeeId,
                                @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                Model model) {

        List<Employee> employees = employeeRepository.findAll();
        model.addAttribute("employees", employees);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        // Convert single ID to list or null for "all employees" logic
        List<Long> effectiveEmployeeIds = (employeeId == null) ? null : List.of(employeeId);

        List<EfficiencyData> efficiencyData = indicatorService.getEfficiencyData(effectiveEmployeeIds, null, startDate, endDate);

        // Filter out entries with no data (all zeros or nulls)
        efficiencyData = efficiencyData.stream()
                .filter(d -> d.getTotalHours() > 0 || d.getProductiveHours() > 0)
                .collect(Collectors.toList());

        model.addAttribute("efficiencyData", efficiencyData);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("selectedEmployeeId", employeeId);

        return "indicators/list";
    }

    @GetMapping("/api/efficiency")
    @ResponseBody
    public List<EfficiencyData> getEfficiencyData(
            @RequestParam(required = false) List<Long> employeeIds,
            @RequestParam(required = false) Long areaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // Convert empty list to null for "all employees"
        List<Long> effectiveEmployeeIds = (employeeIds == null || employeeIds.isEmpty()) ? null : employeeIds;

        // Get the data
        List<EfficiencyData> data = indicatorService.getEfficiencyData(
                effectiveEmployeeIds, areaId, startDate, endDate);

        // Filter out entries with no data (all zeros or nulls)
        return data.stream()
                .filter(d -> d.getTotalHours() > 0 || d.getProductiveHours() > 0)
                .collect(Collectors.toList());
    }
}
