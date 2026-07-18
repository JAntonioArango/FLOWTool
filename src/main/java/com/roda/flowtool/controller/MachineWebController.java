package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Machine;
import com.roda.flowtool.services.MachineService;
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
@RequestMapping("/machines")
public class MachineWebController {

    private final MachineService machineService;

    @GetMapping
    public String getAllMachines(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Machine> machines = machineService.getAllMachines(PageRequest.of(page, 50));
        model.addAttribute("machines", machines);
        return "machines/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("machine", new Machine());
        return "machines/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Machine machine = machineService.findMachineById(id);
        model.addAttribute("machine", machine);
        return "machines/form";
    }

    @PostMapping("/save")
    public String saveMachine(@ModelAttribute Machine machine) {
        if (machine.getId() != null) {
            machineService.updateMachine(machine.getId(), machine);
        } else {
            machineService.createMachine(machine);
        }
        return "redirect:/machines";
    }

    @PostMapping("/{id}/delete")
    public String deleteMachine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            machineService.deleteMachine(id);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete machine: it is still referenced by other records.");
        }
        return "redirect:/machines";
    }
}
