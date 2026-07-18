package com.roda.flowtool.controller;

import com.roda.flowtool.dto.DailyReportWrapper;
import com.roda.flowtool.entities.Activity;
import com.roda.flowtool.entities.DailyReport;
import com.roda.flowtool.entities.Employee;
import com.roda.flowtool.repository.EmployeeRepository;
import com.roda.flowtool.repository.ProcedureRepository;
import com.roda.flowtool.services.ActivityService;
import com.roda.flowtool.services.DailyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/daily-reports")
@RequiredArgsConstructor
public class EmployeeDailyReportController {

    private final DailyReportService dailyReportService;
    private final EmployeeRepository employeeRepository;
    private final ProcedureRepository procedureRepository;
    private final ActivityService activityService;

    @GetMapping
    public String listDailyReports(Model model, Pageable pageable) {
        model.addAttribute("dailyReports", dailyReportService.getAllDailyReports(pageable));
        return "daily-reports/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        DailyReportWrapper wrapper = new DailyReportWrapper();
        wrapper.setDailyReport(new DailyReport());
        model.addAttribute("dailyReportWrapper", wrapper);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("procedures", procedureRepository.findAll());
        model.addAttribute("activitiesJson", new ArrayList<>());
        return "daily-reports/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        DailyReport dailyReport = dailyReportService.findDailyReportById(id);
        DailyReportWrapper wrapper = new DailyReportWrapper();
        wrapper.setDailyReport(dailyReport);

        List<Activity> activities = activityService.findByEmployeeIdAndActivityDate(dailyReport.getEmployeeId(), dailyReport.getDate());
        wrapper.setActivities(activities);

        model.addAttribute("dailyReportWrapper", wrapper);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("procedures", procedureRepository.findAll());

        List<Map<String, Object>> activitiesForJs = new ArrayList<>();
        for (Activity activity : activities) {
            Map<String, Object> activityMap = new HashMap<>();
            activityMap.put("id", activity.getId());
            activityMap.put("time", activity.getTime());
            activityMap.put("realQuantity", activity.getRealQuantity());

            if (activity.getOp() != null) {
                Map<String, Object> opMap = new HashMap<>();
                opMap.put("id", activity.getOp().getId());
                opMap.put("opNumber", activity.getOp().getOpNumber());
                opMap.put("productReference", activity.getOp().getProductReference());
                opMap.put("quantity", activity.getOp().getQuantity());

                if (activity.getOp().getProjectMachine() != null) {
                    Map<String, Object> pmMap = new HashMap<>();
                    pmMap.put("name", activity.getOp().getProjectMachine().getName());
                    opMap.put("projectMachine", pmMap);
                }
                activityMap.put("op", opMap);
            }

            if (activity.getProcedure() != null) {
                Map<String, Object> procMap = new HashMap<>();
                procMap.put("id", activity.getProcedure().getId());
                activityMap.put("procedure", procMap);
            }

            if (activity.getProjectMachine() != null) {
                Map<String, Object> pmMap = new HashMap<>();
                pmMap.put("id", activity.getProjectMachine().getId());
                activityMap.put("projectMachine", pmMap);
            }

            activitiesForJs.add(activityMap);
        }
        model.addAttribute("activitiesJson", activitiesForJs);

        return "daily-reports/form";
    }

    @PostMapping("/save")
    public String saveDailyReport(@ModelAttribute DailyReportWrapper dailyReportWrapper, Model model, RedirectAttributes redirectAttributes) {
        DailyReport dailyReport = dailyReportWrapper.getDailyReport();

        // Validate that all fields are filled
        if (dailyReport.getEmployeeId() == null || dailyReport.getDate() == null || dailyReport.getHoursWorked() == null) {
            model.addAttribute("error", "Please fill all the fields.");
            model.addAttribute("dailyReportWrapper", dailyReportWrapper);
            model.addAttribute("employees", employeeRepository.findAll());
            model.addAttribute("procedures", procedureRepository.findAll());
            model.addAttribute("activitiesJson", new ArrayList<>());
            return "daily-reports/form";
        }

        // Validate that there is at least one activity
        if (dailyReportWrapper.getActivities() == null || dailyReportWrapper.getActivities().isEmpty()) {
            model.addAttribute("error", "At least one activity is required.");
            model.addAttribute("dailyReportWrapper", dailyReportWrapper);
            model.addAttribute("employees", employeeRepository.findAll());
            model.addAttribute("procedures", procedureRepository.findAll());
            model.addAttribute("activitiesJson", new ArrayList<>());
            return "daily-reports/form";
        }

        // Filter out empty activities if any (though the frontend might handle this, good to be safe)
        List<Activity> validActivities = new ArrayList<>();
        for (Activity activity : dailyReportWrapper.getActivities()) {
            if (activity.getTime() != null) {
                validActivities.add(activity);
            }
        }

        if (validActivities.isEmpty()) {
            model.addAttribute("error", "At least one valid activity is required.");
            model.addAttribute("dailyReportWrapper", dailyReportWrapper);
            model.addAttribute("employees", employeeRepository.findAll());
            model.addAttribute("procedures", procedureRepository.findAll());
            model.addAttribute("activitiesJson", new ArrayList<>());
            return "daily-reports/form";
        }

        // Check for duplicates before saving
        if (dailyReport.getId() == null) { // Only for new reports
            boolean exists = dailyReportService.existsByEmployeeIdAndDate(dailyReport.getEmployeeId(), dailyReport.getDate());
            if (exists) {
                redirectAttributes.addFlashAttribute("error", "A daily report for this employee on this date already exists.");
                return "redirect:/daily-reports/new";
            }
        }

        if (dailyReport.getId() == null) {
            dailyReportService.createDailyReport(dailyReport);
        } else {
            dailyReportService.updateDailyReport(dailyReport.getId(), dailyReport);
        }

        Employee employee = employeeRepository.findById(dailyReport.getEmployeeId()).orElse(null);
        for (Activity activity : validActivities) {
            activity.setEmployee(employee);
            activity.setActivityDate(dailyReport.getDate());
            if (activity.getId() == null) {
                activityService.createActivity(activity);
            } else {
                activityService.updateActivity(activity);
            }
        }

        return "redirect:/daily-reports";
    }

    @GetMapping("/{id}")
    public String viewDailyReport(@PathVariable("id") Integer id, Model model) {
        DailyReport dailyReport = dailyReportService.findDailyReportById(id);
        model.addAttribute("dailyReport", dailyReport);
        model.addAttribute("activities", activityService.findByEmployeeIdAndActivityDate(dailyReport.getEmployeeId(), dailyReport.getDate()));
        return "daily-reports/view";
    }

    @PostMapping("/{id}/delete")
    public String deleteDailyReport(@PathVariable("id") Integer id) {
        dailyReportService.deleteDailyReport(id);
        return "redirect:/daily-reports";
    }
}
