package com.cursorpractice.app.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TimeEntryForm {

    @NotNull(message = "案件は必須です")
    private Long projectId;

    @NotNull(message = "作業日は必須です")
    private LocalDate workDate = LocalDate.now();

    @NotNull(message = "時間は必須です")
    @DecimalMin(value = "0.25", message = "時間は0.25以上で入力してください")
    private BigDecimal hours;

    private String description;
    private boolean billable = true;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isBillable() {
        return billable;
    }

    public void setBillable(boolean billable) {
        this.billable = billable;
    }
}
