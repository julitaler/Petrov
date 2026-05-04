package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.InvoiceCreateDto;
import org.example.dto.ProjectCreateDto;
import org.example.dto.TeamMemberDto;
import org.example.model.*;
import org.example.service.*;
import org.example.service.command.RegisterTzCommand;
import org.example.service.command.RejectTzCommand;
import org.example.service.command.TzCommand;
import org.example.service.pricing.CostEstimate;
import org.example.service.pricing.CostStrategyFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Контроллер для роли «Конструктор»: регистрация ТЗ (через {@link TzCommand}),
 * создание проектов, формирование бригады и выставление счетов.
 * Использует фабрику стратегий {@link CostStrategyFactory} для расчёта
 * предварительной стоимости по типу здания.
 */
@Controller
@RequestMapping("/constructor")
public class ConstructorController {

    private final TechnicalAssignmentService tzService;
    private final ProjectService projectService;
    private final InvoiceService invoiceService;
    private final ProjectTeamService teamService;
    private final UserService userService;
    private final CostStrategyFactory costStrategyFactory;

    public ConstructorController(TechnicalAssignmentService tzService,
                                 ProjectService projectService,
                                 InvoiceService invoiceService,
                                 ProjectTeamService teamService,
                                 UserService userService,
                                 CostStrategyFactory costStrategyFactory) {
        this.tzService = tzService;
        this.projectService = projectService;
        this.invoiceService = invoiceService;
        this.teamService = teamService;
        this.userService = userService;
        this.costStrategyFactory = costStrategyFactory;
    }

    private User getCurrentUser(Principal principal) {
        return userService.findByUsername(principal.getName()).orElseThrow();
    }

    @GetMapping("/tz")
    public String tzList(Model model) {
        model.addAttribute("tzList", tzService.findNewTzs());
        return "constructor/tz-list";
    }

    @GetMapping("/tz/{id}")
    public String tzDetail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        TechnicalAssignment tz = tzService.findById(id).orElse(null);
        if (tz == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "ТЗ не найдено");
            return "redirect:/constructor/tz";
        }
        model.addAttribute("tz", tz);
        projectService.findByTzId(id).ifPresent(p -> model.addAttribute("project", p));
        return "constructor/tz-detail";
    }

    @PostMapping("/tz/{id}/register")
    public String registerTz(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        TzCommand cmd = new RegisterTzCommand(tzService, id);
        try {
            cmd.execute();
            redirectAttributes.addFlashAttribute("successMessage", "ТЗ успешно зарегистрировано!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/constructor/tz/" + id;
    }

    @PostMapping("/tz/{id}/reject")
    public String rejectTz(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        TzCommand cmd = new RejectTzCommand(tzService, id);
        try {
            cmd.execute();
            redirectAttributes.addFlashAttribute("successMessage", "ТЗ отклонено.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/constructor/tz";
    }

    @GetMapping("/projects")
    public String projectList(Principal principal, Model model) {
        User constructor = getCurrentUser(principal);
        model.addAttribute("projects", projectService.findByConstructor(constructor.getId()));
        return "constructor/project-list";
    }

    @GetMapping("/projects/new")
    public String projectNewForm(@RequestParam Long tzId,
                                 @RequestParam(value = "estimate", required = false) Boolean estimate,
                                 Model model, RedirectAttributes redirectAttributes) {
        TechnicalAssignment tz = tzService.findById(tzId).orElse(null);
        if (tz == null || tz.getStatus() != TzStatus.REGISTERED) {
            redirectAttributes.addFlashAttribute("errorMessage", "ТЗ не найдено или не зарегистрировано");
            return "redirect:/constructor/tz";
        }
        ProjectCreateDto dto = new ProjectCreateDto();
        dto.setTzId(tzId);
        if (Boolean.TRUE.equals(estimate)) {
            CostEstimate ce = costStrategyFactory.estimate(tz);
            dto.setDesignCost(ce.designCost());
            dto.setConstructionCost(ce.constructionCost());
            model.addAttribute("estimate", ce);
        }
        model.addAttribute("project", dto);
        model.addAttribute("tz", tz);
        return "constructor/project-new";
    }

    @PostMapping("/projects/new")
    public String createProject(@Valid @ModelAttribute("project") ProjectCreateDto dto,
                                BindingResult result,
                                Model model,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            TechnicalAssignment tz = tzService.findById(dto.getTzId()).orElse(null);
            model.addAttribute("tz", tz);
            return "constructor/project-new";
        }
        User constructor = getCurrentUser(principal);
        Project project = projectService.createProject(dto, constructor);
        redirectAttributes.addFlashAttribute("successMessage", "Проект успешно создан!");
        return "redirect:/constructor/projects/" + project.getId();
    }

    @GetMapping("/projects/{id}")
    public String projectDetail(@PathVariable Long id, Principal principal, Model model,
                                RedirectAttributes redirectAttributes) {
        Project project = projectService.findById(id).orElse(null);
        if (project == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Проект не найден");
            return "redirect:/constructor/projects";
        }
        model.addAttribute("project", project);
        model.addAttribute("teamMembers", teamService.findByProject(id));
        model.addAttribute("invoices", invoiceService.findByProject(id));
        model.addAttribute("newMember", new TeamMemberDto());
        model.addAttribute("constructors", userService.findByRole(Role.CONSTRUCTOR));
        model.addAttribute("teamRoles", TeamRole.values());
        return "constructor/project-detail";
    }

    @PostMapping("/projects/{id}/team/add")
    public String addTeamMember(@PathVariable Long id,
                                @Valid @ModelAttribute("newMember") TeamMemberDto dto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Заполните все поля");
            return "redirect:/constructor/projects/" + id;
        }
        try {
            Project project = projectService.findById(id).orElseThrow();
            User constructor = userService.findById(dto.getConstructorId()).orElseThrow();
            teamService.addMember(project, constructor, dto.getTeamRole());
            redirectAttributes.addFlashAttribute("successMessage", "Участник добавлен в команду!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/constructor/projects/" + id;
    }

    @PostMapping("/projects/{id}/team/{tid}/remove")
    public String removeTeamMember(@PathVariable Long id, @PathVariable Long tid,
                                   RedirectAttributes redirectAttributes) {
        teamService.removeMember(tid);
        redirectAttributes.addFlashAttribute("successMessage", "Участник удалён из команды.");
        return "redirect:/constructor/projects/" + id;
    }

    @PostMapping("/projects/{id}/complete")
    public String completeProject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        projectService.completeProject(id);
        redirectAttributes.addFlashAttribute("successMessage", "Проект завершён!");
        return "redirect:/constructor/projects/" + id;
    }

    @PostMapping("/projects/{id}/design")
    public String startDesigning(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        projectService.startDesigning(id);
        redirectAttributes.addFlashAttribute("successMessage", "Проектирование начато!");
        return "redirect:/constructor/projects/" + id;
    }

    @GetMapping("/invoices/new")
    public String invoiceNewForm(@RequestParam Long projectId, Model model,
                                 RedirectAttributes redirectAttributes) {
        Project project = projectService.findById(projectId).orElse(null);
        if (project == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Проект не найден");
            return "redirect:/constructor/projects";
        }
        InvoiceCreateDto dto = new InvoiceCreateDto();
        dto.setProjectId(projectId);
        dto.setAmount(project.getDesignCost());
        dto.setDescription("Счёт за проектирование: " + project.getTechnicalAssignment().getTitle());
        model.addAttribute("invoice", dto);
        model.addAttribute("project", project);
        return "constructor/invoice-new";
    }

    @PostMapping("/invoices/new")
    public String createInvoice(@Valid @ModelAttribute("invoice") InvoiceCreateDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            Project project = projectService.findById(dto.getProjectId()).orElse(null);
            model.addAttribute("project", project);
            return "constructor/invoice-new";
        }
        Project project = projectService.findById(dto.getProjectId()).orElseThrow();
        invoiceService.createInvoice(project, dto.getAmount(), dto.getDescription());
        redirectAttributes.addFlashAttribute("successMessage", "Счёт успешно выставлен!");
        return "redirect:/constructor/projects/" + dto.getProjectId();
    }
}
