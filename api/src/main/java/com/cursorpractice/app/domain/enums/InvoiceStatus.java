package com.cursorpractice.app.domain.enums;

public enum InvoiceStatus {
    DRAFT("下書き"),
    ISSUED("発行済"),
    PAID("入金済"),
    OVERDUE("期限超過"),
    CANCELLED("取消");

    private final String label;

    InvoiceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
