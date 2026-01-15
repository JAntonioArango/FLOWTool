package com.roda.criflow.controller;

import com.roda.criflow.dto.ProjectMachineDto;
import com.roda.criflow.entities.Procedure;
import com.roda.criflow.entities.ProjectMachine;
import com.roda.criflow.services.ProjectMachineService;
import com.roda.criflow.services.ProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/projects-machines")
public class ProjectMachineWebController {

    private final ProjectMachineService projectMachineService;
    private final ProcedureService procedureService;

    @GetMapping
    public String getAllProjectMachines(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<ProjectMachine> projectMachines = projectMachineService.getAllProjectMachines(PageRequest.of(page, 50));
        model.addAttribute("projectMachines", projectMachines);
        return "projects-machines/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("projectMachine", new ProjectMachine());
        addDropdownData(model);
        return "projects-machines/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        ProjectMachine projectMachine = projectMachineService.findProjectMachineById(id);
        model.addAttribute("projectMachine", projectMachine);
        addDropdownData(model);
        return "projects-machines/form";
    }

    @PostMapping("/save")
    public String saveProjectMachine(@ModelAttribute ProjectMachine projectMachine, @RequestParam("procedure.id") Long procedureId) {
        Procedure procedure = procedureService.findProcedureById(procedureId);
        projectMachine.setProcedure(procedure);
        if (projectMachine.getId() != null) {
            projectMachineService.updateProjectMachine(projectMachine.getId(), projectMachine);
        } else {
            projectMachineService.createProjectMachine(projectMachine);
        }
        return "redirect:/projects-machines";
    }

    @PostMapping("/{id}/delete")
    public String deleteProjectMachine(@PathVariable Long id) {
        projectMachineService.deleteProjectMachine(id);
        return "redirect:/projects-machines";
    }

    @GetMapping("/api/projects-machines/{id}")
    @ResponseBody
    public ResponseEntity<ProjectMachine> getProjectMachineById(@PathVariable Long id) {
        try {
            ProjectMachine projectMachine = projectMachineService.findProjectMachineById(id);
            return ResponseEntity.ok(projectMachine);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/api/projects-machines/by-procedure/{procedureId}")
    @ResponseBody
    public ResponseEntity<List<ProjectMachineDto>> getProjectMachinesByProcedure(@PathVariable Long procedureId) {
        try {
            List<ProjectMachine> projectMachines = projectMachineService.findByProcedureId(procedureId);

            List<ProjectMachineDto> dtos = projectMachines.stream()
                    .map(pm -> {
                        ProjectMachineDto dto = new ProjectMachineDto();
                        dto.setId(pm.getId());
                        dto.setName(pm.getName());
                        if (pm.getProcedure() != null) {
                            dto.setProcedureId(pm.getProcedure().getId());
                            dto.setProcedureName(pm.getProcedure().getProcedureName());
                        }
                        return dto;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-procedure/{procedureId}")
    public ResponseEntity<List<ProjectMachine>> getByProcedure(
            @PathVariable Long procedureId
    ) {
        return ResponseEntity.ok(
                projectMachineService.findByProcedureId(procedureId)
        );
    }

    private void addDropdownData(Model model) {
        model.addAttribute("procedures", procedureService.getAllProcedures());
    }
}
