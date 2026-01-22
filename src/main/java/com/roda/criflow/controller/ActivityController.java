package com.roda.criflow.controller;

import com.roda.criflow.entities.Activity;
import com.roda.criflow.entities.DailyReport;
import com.roda.criflow.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
    public String listActivities(Model model, Pageable pageable) {
        Page<Activity> activities = activityService.getAllActivities(pageable);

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




//    private final ActivityService activityService;
//    private final EmployeeService employeeService;
//    private final ProcedureService procedureService;
//    private final OpService opService;
//    private final ProjectMachineService projectMachineService;
//    private final DailyReportService dailyReportService;
//
//    @GetMapping
//    public String getAllActivitiesView(Model model, @RequestParam(defaultValue = "0") int page) {
//        Page<Activity> activities = activityService.getAllActivities(PageRequest.of(page, 50));
//        model.addAttribute("activities", activities);
//        return "activities/list";
//    }
//
//    @GetMapping("/new")
//    public String showCreateForm(Model model) {
//        model.addAttribute("activity", new Activity());
//        addDropdownData(model);
//        return "activities/form";
//    }
//
//    @GetMapping("/{id}/edit")
//    public String showEditForm(@PathVariable Long id, Model model) {
//        Activity activity = activityService.findActivityById(id);
//
//        if (activity.getEmployee() != null && activity.getActivityDate() != null) {
//            Optional<DailyReport> dailyReport = dailyReportService.findByEmployeeIdAndDate(
//                    activity.getEmployee().getId(),
//                    activity.getActivityDate()
//            );
//
//            if (dailyReport.isPresent()) {
//                return "redirect:/daily-reports/" + dailyReport.get().getId() + "/edit";
//            }
//        }
//
//        model.addAttribute("activity", activity);
//        addDropdownData(model);
//        return "activities/form";
//    }
//
//    @PostMapping("/save")
//    public String saveActivity(@ModelAttribute Activity activity) {
//        if (activity.getId() != null) {
//            activityService.updateActivity(activity);
//        } else {
//            activityService.createActivity(activity);
//        }
//        return "redirect:/activities";
//    }
//
//    @PostMapping("/{id}/delete")
//    public String deleteActivityWeb(@PathVariable Long id) {
//        activityService.deleteActivity(id);
//        return "redirect:/activities";
//    }
//
//    private void addDropdownData(Model model) {
//        model.addAttribute("employees", employeeService.getAllEmployees());
//        model.addAttribute("procedures", procedureService.getAllProcedures());
//        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
//    }
}
