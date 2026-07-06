package com.cursorpractice.app.web.form;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceForm {

    @NotNull(message = "案件は必須です")
    private Long projectId;

    @NotNull(message = "発行日は必須です")
    private LocalDate issueDate = LocalDate.now();

    @NotNull(message = "支払期限は必須です")
    private LocalDate dueDate = LocalDate.now().plusDays(30);

    @NotNull(message = "税率は必須です")
    private BigDecimal taxRate = new BigDecimal("0.1000");

    private String note;

    @Valid
    private List<InvoiceItemForm> items = new ArrayList<>();

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<InvoiceItemForm> getItems() {
        return items;
    }

    public void setItems(List<InvoiceItemForm> items) {
        this.items = items;
    }
}
