package com.cursorpractice.app.domain.enums;

public enum ContractType {
    HOURLY("時間単価"),
    FIXED("固定額");

    private final String label;

    ContractType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
