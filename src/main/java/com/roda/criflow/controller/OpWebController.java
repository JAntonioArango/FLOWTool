package com.roda.criflow.controller;

import com.roda.criflow.entities.Activity;
import com.roda.criflow.entities.Op;
import com.roda.criflow.services.OpService;
import com.roda.criflow.services.ProjectMachineService;
import com.roda.criflow.types.OpPriority;
import com.roda.criflow.types.OpState;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/ops")
@RequiredArgsConstructor
public class OpWebController {

    private final OpService opService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getAllOps(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Op> ops = opService.getAllOps(PageRequest.of(page, 50));
        model.addAttribute("ops", ops);
        return "ops/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("op", new Op());
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        model.addAttribute("opPriorities", OpPriority.values());
        model.addAttribute("opStates", OpState.values());
        return "ops/form";
    }

    @PostMapping("/save")
    public String saveOp(@ModelAttribute Op op) {
        if (op.getId() == null) {
            opService.createOp(op);
        } else {
            opService.updateOp(op.getId(), op);
        }
        return "redirect:/ops";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Op op = opService.findOpById(id);
        model.addAttribute("op", op);
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        model.addAttribute("opPriorities", OpPriority.values());
        model.addAttribute("opStates", OpState.values());
        return "ops/form";
    }

    @GetMapping("/{id}/view")
    public String viewOp(@PathVariable Long id, Model model) {
        Op op = opService.findOpById(id);
        List<Activity> activities = opService.getActivitiesByOpId(id);
        long totalTime = activities.stream().mapToLong(Activity::getTime).sum();
        model.addAttribute("op", op);
        model.addAttribute("activities", activities);
        model.addAttribute("totalTime", totalTime);
        return "ops/view";
    }

    @PostMapping("/{id}/delete")
    public String deleteOp(@PathVariable Long id) {
        opService.deleteOp(id);
        return "redirect:/ops";
    }
}
