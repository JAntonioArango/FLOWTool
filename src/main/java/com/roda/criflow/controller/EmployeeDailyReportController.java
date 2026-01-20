package com.roda.criflow.controller;

import com.roda.criflow.dto.DailyReportWrapper;
import com.roda.criflow.entities.Activity;
import com.roda.criflow.entities.DailyReport;
import com.roda.criflow.entities.Employee;
import com.roda.criflow.repository.EmployeeRepository;
import com.roda.criflow.repository.ProcedureRepository;
import com.roda.criflow.services.ActivityService;
import com.roda.criflow.services.DailyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        return "daily-reports/form";
    }

    @PostMapping("/save")
    public String saveDailyReport(@ModelAttribute DailyReportWrapper dailyReportWrapper) {
        DailyReport dailyReport = dailyReportWrapper.getDailyReport();
        
        if (dailyReport.getId() == null) {
            dailyReport = dailyReportService.createDailyReport(dailyReport);
        } else {
            dailyReport = dailyReportService.updateDailyReport(dailyReport.getId(), dailyReport);
        }

        if (dailyReportWrapper.getActivities() != null) {
            Employee employee = employeeRepository.findById(dailyReport.getEmployeeId()).orElse(null);
            for (Activity activity : dailyReportWrapper.getActivities()) {
                if (activity.getTime() != null) {
                    activity.setEmployee(employee);
                    activity.setActivityDate(dailyReport.getDate());
                    if (activity.getId() != null) {
                        activityService.updateActivity(activity);
                    } else {
                        activityService.createActivity(activity);
                    }
                }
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
