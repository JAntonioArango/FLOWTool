package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Project;
import com.roda.flowtool.services.ProjectService;
import com.roda.flowtool.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/projects")
public class ProjectWebController {

    private final ProjectService projectService;
    private final EmployeeService employeeService;

    @GetMapping
    public String getAllProjects(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Project> projects = projectService.getAllProjects(PageRequest.of(page, 50));
        model.addAttribute("projects", projects);
        return "projects/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("project", new Project());
        addDropdownData(model);
        return "projects/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Project project = projectService.findProjectById(id);
        model.addAttribute("project", project);
        addDropdownData(model);
        return "projects/form";
    }

    @PostMapping("/save")
    public String saveProject(@ModelAttribute Project project) {
        if (project.getId() != null) {
            projectService.updateProject(project.getId(), project);
        } else {
            projectService.createProject(project);
        }
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return "redirect:/projects";
    }

    @GetMapping("/api/projects/{id}")
    @ResponseBody
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        try {
            Project project = projectService.findProjectById(id);
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    private void addDropdownData(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
    }
}
