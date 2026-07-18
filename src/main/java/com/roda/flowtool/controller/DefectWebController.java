package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Defect;
import com.roda.flowtool.services.DefectService;
import com.roda.flowtool.services.EmployeeService;
import com.roda.flowtool.services.OpService;
import com.roda.flowtool.services.ProjectService;
import com.roda.flowtool.services.ProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/defects")
public class DefectWebController {

    private final DefectService defectService;
    private final ProcedureService procedureService;
    private final EmployeeService employeeService;
    private final OpService opService;
    private final ProjectService projectService;

    @GetMapping
    public String getAllDefects(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Defect> defects = defectService.getAllDefects(PageRequest.of(page, 50));
        model.addAttribute("defects", defects);
        return "defects/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("defect", new Defect());
        addDropdownData(model);
        return "defects/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Defect defect = defectService.findDefectById(id);
        model.addAttribute("defect", defect);
        addDropdownData(model);
        return "defects/form";
    }

    @PostMapping("/save")
    public String saveDefect(@ModelAttribute Defect defect) {
        if (defect.getId() != null) {
            defectService.updateDefect(defect.getId(), defect);
        } else {
            defectService.createDefect(defect);
        }
        return "redirect:/defects";
    }

    @PostMapping("/{id}/delete")
    public String deleteDefect(@PathVariable Long id) {
        defectService.deleteDefect(id);
        return "redirect:/defects";
    }

    private void addDropdownData(Model model) {
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("ops", opService.getAllOps(Pageable.ofSize(50)));
        model.addAttribute("projects", projectService.getAllProjects());
    }
}
