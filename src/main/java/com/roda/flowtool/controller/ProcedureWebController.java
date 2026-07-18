package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Procedure;
import com.roda.flowtool.services.ProcedureService;
import com.roda.flowtool.services.AreaService;
import com.roda.flowtool.services.ProjectMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/procedures")
public class ProcedureWebController {

    private final ProcedureService procedureService;
    private final AreaService areaService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getAllProcedures(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Procedure> procedures = procedureService.getAllProcedures(PageRequest.of(page, 50));
        model.addAttribute("procedures", procedures);
        model.addAttribute("areas", areaService.getAllAreas());
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        return "procedures/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("procedure", new Procedure());
        model.addAttribute("areas", areaService.getAllAreas());
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        return "procedures/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Procedure procedure = procedureService.findProcedureById(id);
        model.addAttribute("procedure", procedure);
        model.addAttribute("areas", areaService.getAllAreas());
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        return "procedures/form";
    }

    @PostMapping("/save")
    public String saveProcedure(@ModelAttribute Procedure procedure) {
        if (procedure.getId() != null) {
            procedureService.updateProcedure(procedure.getId(), procedure);
        } else {
            procedureService.createProcedure(procedure);
        }
        return "redirect:/procedures";
    }

    @PostMapping("/{id}/delete")
    public String deleteProcedure(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            procedureService.deleteProcedure(id);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete procedure: it still has project machines, activities, quotas, or non-conformances assigned to it.");
        }
        return "redirect:/procedures";
    }
}
