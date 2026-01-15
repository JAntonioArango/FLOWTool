package com.roda.criflow.controller;

import com.roda.criflow.entities.Activity;
import com.roda.criflow.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final EmployeeService employeeService;
    private final ProcedureService procedureService;
    private final OpService opService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getAllActivitiesView(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Activity> activities = activityService.getAllActivities(PageRequest.of(page, 50));
        model.addAttribute("activities", activities);
        return "activities/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activity", new Activity());
        addDropdownData(model);
        return "activities/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Activity activity = activityService.findActivityById(id);
        model.addAttribute("activity", activity);
        addDropdownData(model);
        return "activities/form";
    }

    @PostMapping("/save")
    public String saveActivity(@ModelAttribute Activity activity) {
        if (activity.getId() != null) {
            activityService.updateActivity(activity);
        } else {
            activityService.createActivity(activity);
        }
        return "redirect:/activities";
    }

    @PostMapping("/{id}/delete")
    public String deleteActivityWeb(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return "redirect:/activities";
    }

    private void addDropdownData(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
    }
}
