package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Activity;
import com.roda.flowtool.entities.DailyReport;
import com.roda.flowtool.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final EmployeeService employeeService;
    private final ProcedureService procedureService;

    @GetMapping
    public String listActivities(Model model,
                                 @RequestParam(required = false) Long employeeId,
                                 @RequestParam(required = false) Long procedureId,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 Pageable pageable) {
        Page<Activity> activities;

        if (employeeId != null || procedureId != null || date != null) {
            activities = activityService.getActivitiesWithFilters(employeeId, procedureId, date, pageable);
        } else {
            activities = activityService.getAllActivities(pageable);
        }

        // Calculate productive hours for each activity
        Map<Long, Double> productiveHoursMap = new HashMap<>();
        for (Activity activity : activities.getContent()) {
            Double productiveHours = activityService.calculateProductiveHours(activity);
            if (productiveHours != null) {
                productiveHoursMap.put(activity.getId(), productiveHours);
            }
        }

        model.addAttribute("activities", activities);
        model.addAttribute("productiveHoursMap", productiveHoursMap);
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("selectedEmployeeId", employeeId);
        model.addAttribute("selectedProcedureId", procedureId);
        model.addAttribute("selectedDate", date);

        return "activities/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activity", new Activity());
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("procedures", procedureService.getAllProcedures());
        return "activities/form";
    }

    @PostMapping("/save")
    public String saveActivity(@ModelAttribute Activity activity) {
        if (activity.getId() == null) {
            activityService.createActivity(activity);
        } else {
            activityService.updateActivity(activity);
        }
        return "redirect:/activities";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Activity activity = activityService.findActivityById(id);
        model.addAttribute("activity", activity);
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("procedures", procedureService.getAllProcedures());
        return "activities/form";
    }

    @PostMapping("/{id}/delete")
    public String deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return "redirect:/activities";
    }
}