package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Quota;
import com.roda.flowtool.services.QuotaService;
import com.roda.flowtool.services.ProcedureService;
import com.roda.flowtool.services.ProjectMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@Controller
@RequiredArgsConstructor
@RequestMapping("/quotas")
public class QuotaWebController {

    private final QuotaService quotaService;
    private final ProcedureService procedureService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getAllQuotas(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Quota> quotas = quotaService.getAllQuotas(PageRequest.of(page, 50));
        model.addAttribute("quotas", quotas);
        model.addAttribute("procedures", procedureService.getAllProcedures());
        return "quotas/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("quota", new Quota());
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("projectMachines", Collections.emptyList()); // Start with an empty list
        return "quotas/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Quota quota = quotaService.findQuotaById(id);
        model.addAttribute("quota", quota);
        model.addAttribute("procedures", procedureService.getAllProcedures());
        model.addAttribute("projectMachines", Collections.emptyList()); // JavaScript will load the correct ones
        return "quotas/form";
    }

    @PostMapping("/save")
    public String saveQuota(@ModelAttribute Quota quota) {
        if (quota.getId() != null) {
            quotaService.updateQuota(quota.getId(), quota);
        } else {
            quotaService.createQuota(quota);
        }
        return "redirect:/quotas";
    }

    @PostMapping("/{id}/delete")
    public String deleteQuota(@PathVariable Long id) {
        quotaService.deleteQuota(id);
        return "redirect:/quotas";
    }
}
