package com.roda.criflow.controller;

import com.roda.criflow.services.IndicatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class IndicatorController {

    private final IndicatorService indicatorService;

    @GetMapping("/indicators/list")
    public String getIndicatorsList(@RequestParam(value = "employeeIds", required = false) List<Long> employeeIds,
                                    @RequestParam(value = "areaId", required = false) Long areaId,
                                    @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                    @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                    Model model) {
        model.addAttribute("efficiencyData", indicatorService.getEfficiencyData(employeeIds, areaId, startDate, endDate));
        model.addAttribute("totalHoursWorked", indicatorService.getTotalHoursWorked(startDate, endDate));
        return "indicators/list";
    }
}
