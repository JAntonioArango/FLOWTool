package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Op;
import com.roda.flowtool.services.OpService;
import com.roda.flowtool.services.ProjectMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/wip")
@RequiredArgsConstructor
public class WipWebController {

    private final OpService opService;
    private final ProjectMachineService projectMachineService;

    @GetMapping
    public String getWip(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(required = false) String searchType,
                         @RequestParam(required = false) String searchValue) {

        Page<Op> opsPage;

        if (searchType != null && !searchType.isEmpty() && searchValue != null && !searchValue.isEmpty()) {
            opsPage = opService.searchOps(searchType, searchValue, PageRequest.of(page, 50));
        } else {
            opsPage = opService.getAllOps(PageRequest.of(page, 50));
        }

        model.addAttribute("opsPage", opsPage);
        model.addAttribute("projectMachines", projectMachineService.getAllProjectMachines());
        model.addAttribute("searchType", searchType);
        model.addAttribute("searchValue", searchValue);

        return "wip/index";
    }
}
