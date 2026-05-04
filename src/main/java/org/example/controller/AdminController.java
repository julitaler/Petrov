package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ProjectCreateDto;
import org.example.model.Project;
import org.example.model.Role;
import org.example.model.TechnicalAssignment;
import org.example.model.TzStatus;
import org.example.model.User;
import org.example.service.ProjectService;
import org.example.service.TechnicalAssignmentService;
import org.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Контроллер для роли «Администратор»: список пользователей, обзор всех ТЗ
 * и проектов, ручное создание проекта на основе зарегистрированного ТЗ.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final TechnicalAssignmentService tzService;
    private final ProjectService projectService;

    public AdminController(UserService userService,
                           TechnicalAssignmentService tzService,
                           ProjectService projectService) {
        this.userService = userService;
        this.tzService = tzService;
        this.projectService = projectService;
    }

    @GetMapping("/users")
    public String userList(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/tz")
    public String tzList(Model model) {
        model.addAttribute("tzList", tzService.findAll());
        return "admin/tz-list";
    }

    @GetMapping("/projects")
    public String projectList(Model model) {
        model.addAttribute("projects", projectService.findAll());
        return "admin/projects";
    }

    @GetMapping("/projects/new")
    public String projectNewForm(Model model) {
        model.addAttribute("project", new ProjectCreateDto());
        model.addAttribute("availableTzs", tzService.findRegisteredTzs());
        model.addAttribute("constructors", userService.findByRole(Role.CONSTRUCTOR));
        return "admin/project-new";
    }

    @PostMapping("/projects/new")
    public String createProject(@Valid @ModelAttribute("project") ProjectCreateDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (dto.getLeadConstructorId() == null) {
            result.rejectValue("leadConstructorId", "NotNull", "Выберите ведущего конструктора");
        }
        if (result.hasErrors()) {
            model.addAttribute("availableTzs", tzService.findRegisteredTzs());
            model.addAttribute("constructors", userService.findByRole(Role.CONSTRUCTOR));
            return "admin/project-new";
        }
        TechnicalAssignment tz = tzService.findById(dto.getTzId()).orElse(null);
        if (tz == null || tz.getStatus() != TzStatus.REGISTERED) {
            redirectAttributes.addFlashAttribute("errorMessage", "ТЗ не найдено или не зарегистрировано");
            return "redirect:/admin/projects/new";
        }
        User constructor = userService.findById(dto.getLeadConstructorId()).orElse(null);
        if (constructor == null || constructor.getRole() != Role.CONSTRUCTOR) {
            redirectAttributes.addFlashAttribute("errorMessage", "Конструктор не найден");
            return "redirect:/admin/projects/new";
        }
        try {
            Project project = projectService.createProject(dto, constructor);
            redirectAttributes.addFlashAttribute("successMessage", "Проект успешно создан!");
            return "redirect:/admin/projects";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/projects/new";
        }
    }
}
