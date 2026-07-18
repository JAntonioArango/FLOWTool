package com.roda.flowtool.controller;

import com.roda.flowtool.entities.User;
import com.roda.flowtool.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserWebController {

    private final UserService userService;

    @GetMapping
    public String getAllUsers(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<User> users = userService.getAllUsers(PageRequest.of(page, 50));
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        return "users/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        model.addAttribute("user", user);
        return "users/form";
    }

    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute User user, BindingResult bindingResult) {
        if (user.getId() == null && (user.getPassword() == null || user.getPassword().isBlank())) {
            bindingResult.rejectValue("password", "NotBlank", "Password is required");
        }
        if (bindingResult.hasErrors()) {
            return "users/form";
        }
        if (user.getId() != null) {
            userService.updateUser(user.getId(), user);
        } else {
            userService.createUser(user);
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }
}
