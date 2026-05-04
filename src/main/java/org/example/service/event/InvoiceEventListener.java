package org.example.service.event;

import org.example.model.Invoice;

/**
 * Реализация шаблона GoF <b>Observer</b>: подписчики получают уведомления
 * о смене статуса счёта. Регистрация выполняется автоматически Spring'ом
 * через инъекцию списка реализаций в {@link org.example.service.InvoiceService}.
 */
public interface InvoiceEventListener {

    /** Вызывается после успешной оплаты счёта. */
    void onInvoicePaid(Invoice invoice);

    /** Вызывается после выставления нового счёта. */
    default void onInvoiceCreated(Invoice invoice) {
    }
}
