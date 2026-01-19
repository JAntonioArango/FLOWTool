package com.roda.criflow.controller;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.entities.Employee;
import com.roda.criflow.repository.EmployeeRepository;
import com.roda.criflow.services.IndicatorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class IndicatorsController {
    private final EmployeeRepository employeeRepository;
    private final IndicatorService indicatorService;

    public IndicatorsController(EmployeeRepository employeeRepository, IndicatorService indicatorService) {
        this.employeeRepository = employeeRepository;
        this.indicatorService = indicatorService;
    }

    @GetMapping("/indicators")
    public String getIndicators(@RequestParam(name = "employeeId", required = false) List<Long> employeeIds,
                                @RequestParam(name = "startDate", required = false) LocalDate startDate,
                                @RequestParam(name = "endDate", required = false) LocalDate endDate,
                                Model model) {

        List<Employee> employees = employeeRepository.findAll();
        model.addAttribute("employees", employees);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<EfficiencyData> efficiencyData = indicatorService.getEfficiencyData(employeeIds, null, startDate, endDate);

        model.addAttribute("efficiencyData", efficiencyData);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "indicators/list";
    }
}
