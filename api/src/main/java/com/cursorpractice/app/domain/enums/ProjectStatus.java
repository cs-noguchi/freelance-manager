package com.cursorpractice.app.domain.enums;

public enum ProjectStatus {
    PROSPECT("見込み"),
    ACTIVE("進行中"),
    ON_HOLD("保留"),
    COMPLETED("完了"),
    CANCELLED("中止");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
