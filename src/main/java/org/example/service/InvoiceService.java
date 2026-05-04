package org.example.service;

import org.example.model.Invoice;
import org.example.model.InvoiceStatus;
import org.example.model.Project;
import org.example.repository.InvoiceRepository;
import org.example.service.event.InvoiceEventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Сервис управления счетами.
 * Реализует субъекта в шаблоне GoF <b>Observer</b>: при изменении состояния счёта
 * рассылает уведомления зарегистрированным {@link InvoiceEventListener}.
 */
@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final List<InvoiceEventListener> listeners;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          List<InvoiceEventListener> listeners) {
        this.invoiceRepository = invoiceRepository;
        this.listeners = listeners;
    }

    /** Выставление счёта заказчику. Уведомляет подписчиков. */
    public Invoice createInvoice(Project project, Double amount, String description) {
        Invoice invoice = new Invoice();
        invoice.setProject(project);
        invoice.setCustomer(project.getTechnicalAssignment().getCustomer());
        invoice.setAmount(amount);
        invoice.setDescription(description);
        Invoice saved = invoiceRepository.save(invoice);
        listeners.forEach(l -> l.onInvoiceCreated(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Invoice> findByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerIdOrderByIssuedDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<Invoice> findByProject(Long projectId) {
        return invoiceRepository.findByProjectIdOrderByIssuedDateDesc(projectId);
    }

    @Transactional(readOnly = true)
    public Optional<Invoice> findById(Long id) {
        return invoiceRepository.findById(id);
    }

    /** Оплата счёта заказчиком. Уведомляет подписчиков. */
    public void payInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElseThrow();
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidDate(LocalDateTime.now());
        Invoice saved = invoiceRepository.save(invoice);
        listeners.forEach(l -> l.onInvoicePaid(saved));
    }

    public void cancelInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElseThrow();
        invoice.setStatus(InvoiceStatus.CANCELLED);
        invoiceRepository.save(invoice);
    }
}
