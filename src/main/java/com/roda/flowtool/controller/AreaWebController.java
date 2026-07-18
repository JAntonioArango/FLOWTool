package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Area;
import com.roda.flowtool.services.AreaService;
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
@RequestMapping("/areas")
public class AreaWebController {

    private final AreaService areaService;

    @GetMapping
    public String getAllAreas(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Area> areas = areaService.getAllAreas(PageRequest.of(page, 50));
        model.addAttribute("areas", areas);
        return "areas/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("area", new Area());
        return "areas/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Area area = areaService.findAreaById(id);
        model.addAttribute("area", area);
        return "areas/form";
    }

    @PostMapping("/save")
    public String saveArea(@ModelAttribute Area area) {
        if (area.getId() != null) {
            areaService.updateArea(area.getId(), area);
        } else {
            areaService.createArea(area);
        }
        return "redirect:/areas";
    }

    @PostMapping("/{id}/delete")
    public String deleteArea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            areaService.deleteArea(id);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete area: it still has procedures assigned to it.");
        }
        return "redirect:/areas";
    }
}
