package org.example.model;

public enum InvoiceStatus {
    PENDING("Ожидает оплаты"),
    PAID("Оплачен"),
    CANCELLED("Отменён");

    private final String displayName;

    InvoiceStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
