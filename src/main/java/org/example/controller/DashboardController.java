package org.example.controller;

import org.example.model.User;
import org.example.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String dashboard(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElseThrow();

        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin/users";
            case CUSTOMER -> "redirect:/customer/tz";
            case CONSTRUCTOR -> "redirect:/constructor/tz";
        };
    }
}
