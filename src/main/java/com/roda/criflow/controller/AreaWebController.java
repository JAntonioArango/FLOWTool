package com.roda.criflow.controller;

import com.roda.criflow.entities.Area;
import com.roda.criflow.services.AreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
    public String deleteArea(@PathVariable Long id) {
        areaService.deleteArea(id);
        return "redirect:/areas";
    }
}
