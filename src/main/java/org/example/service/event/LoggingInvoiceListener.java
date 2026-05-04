package org.example.service.event;

import org.example.model.Invoice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Простой подписчик-логгер для событий счёта.
 * Демонстрирует подключение реализации шаблона Observer.
 */
@Component
public class LoggingInvoiceListener implements InvoiceEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoggingInvoiceListener.class);

    @Override
    public void onInvoicePaid(Invoice invoice) {
        log.info("Счёт #{} оплачен заказчиком {} на сумму {} руб.",
                invoice.getId(),
                invoice.getCustomer() != null ? invoice.getCustomer().getUsername() : "?",
                invoice.getAmount());
    }

    @Override
    public void onInvoiceCreated(Invoice invoice) {
        log.info("Выставлен счёт #{} по проекту #{} на сумму {} руб.",
                invoice.getId(),
                invoice.getProject() != null ? invoice.getProject().getId() : null,
                invoice.getAmount());
    }
}
