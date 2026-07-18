package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Nc;
import com.roda.flowtool.services.NcService;
import com.roda.flowtool.services.ProcedureService;
import com.roda.flowtool.services.DefectService;
import com.roda.flowtool.services.EmployeeService;
import com.roda.flowtool.services.OpService;
import com.roda.flowtool.services.ProjectMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ncs")
public class NcWebController {

    private final NcService ncService;
    private final ProcedureService procedureService;
    private final DefectService defectService;
    private final EmployeeService employeeService;
    private final OpService opService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getAllNcs(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Nc> ncs = ncService.getAllNcs(PageRequest.of(page, 50));
        model.addAttribute("ncs", ncs);
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("defects", defectService.getAllDefects());
        return "ncs/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("nc", new Nc());
        addDropdownData(model);
        return "ncs/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Nc nc = ncService.findNcById(id);
        model.addAttribute("nc", nc);
        addDropdownData(model);
        return "ncs/form";
    }

    @PostMapping("/save")
    public String saveNc(@ModelAttribute Nc nc) {
        if (nc.getId() != null) {
            ncService.updateNc(nc.getId(), nc);
        } else {
            ncService.createNc(nc);
        }
        return "redirect:/ncs";
    }

    @PostMapping("/{id}/delete")
    public String deleteNc(@PathVariable Long id) {
        ncService.deleteNc(id);
        return "redirect:/ncs";
    }

    private void addDropdownData(Model model) {
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("defects", defectService.getAllDefects());
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("ops", opService.getAllOps(Pageable.ofSize(50)));
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
    }
}
