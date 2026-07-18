package com.roda.flowtool.controller;

import com.roda.flowtool.entities.Employee;
import com.roda.flowtool.services.EmployeeService;
import com.roda.flowtool.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeWebController {

    private final EmployeeService employeeService;
    private final UserService userService;

    @GetMapping
    public String getAllEmployees(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Employee> employees = employeeService.getAllEmployees(PageRequest.of(page, 50));
        model.addAttribute("employees", employees);
        return "employees/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new Employee());
        addDropdownData(model);
        return "employees/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Employee employee = employeeService.findEmployeeById(id);
        model.addAttribute("employee", employee);
        addDropdownData(model);
        return "employees/form";
    }

    @PostMapping("/save")
    public String saveEmployee(@ModelAttribute Employee employee) {
        if (employee.getId() != null) {
            employeeService.updateEmployee(employee.getId(), employee);
        } else {
            employeeService.createEmployee(employee);
        }
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/employees";
    }

    private void addDropdownData(Model model) {
        model.addAttribute("users", userService.getAllUsers());
    }
}
