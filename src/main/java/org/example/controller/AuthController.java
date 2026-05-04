package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.UserRegistrationDto;
import org.example.model.Role;
import org.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        model.addAttribute("roles", new Role[]{Role.CUSTOMER, Role.CONSTRUCTOR});
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (dto.getRole() == Role.ADMIN) {
            result.rejectValue("role", "error.role", "Недопустимая роль");
        }

        if (result.hasErrors()) {
            model.addAttribute("roles", new Role[]{Role.CUSTOMER, Role.CONSTRUCTOR});
            return "register";
        }

        try {
            userService.registerUser(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Регистрация успешна! Войдите в систему.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            result.rejectValue("username", "error.username", e.getMessage());
            model.addAttribute("roles", new Role[]{Role.CUSTOMER, Role.CONSTRUCTOR});
            return "register";
        }
    }
}
