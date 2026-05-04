package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.TzCreateDto;
import org.example.model.BuildingType;
import org.example.model.Invoice;
import org.example.model.TechnicalAssignment;
import org.example.model.User;
import org.example.service.InvoiceService;
import org.example.service.ProjectService;
import org.example.service.TechnicalAssignmentService;
import org.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Контроллер для роли «Заказчик»: подача и просмотр Технических заданий,
 * просмотр и оплата выставленных счетов.
 */
@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final TechnicalAssignmentService tzService;
    private final InvoiceService invoiceService;
    private final ProjectService projectService;
    private final UserService userService;

    public CustomerController(TechnicalAssignmentService tzService,
                              InvoiceService invoiceService,
                              ProjectService projectService,
                              UserService userService) {
        this.tzService = tzService;
        this.invoiceService = invoiceService;
        this.projectService = projectService;
        this.userService = userService;
    }

    private User getCurrentUser(Principal principal) {
        return userService.findByUsername(principal.getName()).orElseThrow();
    }

    @GetMapping("/tz")
    public String tzList(Principal principal, Model model) {
        User customer = getCurrentUser(principal);
        model.addAttribute("tzList", tzService.findByCustomer(customer.getId()));
        return "customer/tz-list";
    }

    @GetMapping("/tz/new")
    public String tzNewForm(Model model) {
        model.addAttribute("tz", new TzCreateDto());
        model.addAttribute("buildingTypes", BuildingType.values());
        return "customer/tz-new";
    }

    @PostMapping("/tz/new")
    public String createTz(@Valid @ModelAttribute("tz") TzCreateDto dto,
                           BindingResult result,
                           Model model,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("buildingTypes", BuildingType.values());
            return "customer/tz-new";
        }
        User customer = getCurrentUser(principal);
        tzService.create(dto, customer);
        redirectAttributes.addFlashAttribute("successMessage", "Техническое задание успешно создано!");
        return "redirect:/customer/tz";
    }

    @GetMapping("/tz/{id}")
    public String tzDetail(@PathVariable Long id, Principal principal, Model model,
                           RedirectAttributes redirectAttributes) {
        TechnicalAssignment tz = tzService.findById(id).orElse(null);
        if (tz == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "ТЗ не найдено");
            return "redirect:/customer/tz";
        }
        User customer = getCurrentUser(principal);
        if (!tz.getCustomer().getId().equals(customer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Доступ запрещён");
            return "redirect:/customer/tz";
        }
        model.addAttribute("tz", tz);
        projectService.findByTzId(id).ifPresent(project -> model.addAttribute("project", project));
        return "customer/tz-detail";
    }

    @GetMapping("/invoices")
    public String invoiceList(Principal principal, Model model) {
        User customer = getCurrentUser(principal);
        model.addAttribute("invoices", invoiceService.findByCustomer(customer.getId()));
        return "customer/invoices";
    }

    @PostMapping("/invoices/{id}/pay")
    public String payInvoice(@PathVariable Long id, Principal principal,
                             RedirectAttributes redirectAttributes) {
        User customer = getCurrentUser(principal);
        Invoice invoice = invoiceService.findById(id).orElse(null);
        if (invoice == null || !invoice.getCustomer().getId().equals(customer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Счёт не найден");
            return "redirect:/customer/invoices";
        }
        invoiceService.payInvoice(id);
        redirectAttributes.addFlashAttribute("successMessage", "Счёт успешно оплачен!");
        return "redirect:/customer/invoices";
    }
}
