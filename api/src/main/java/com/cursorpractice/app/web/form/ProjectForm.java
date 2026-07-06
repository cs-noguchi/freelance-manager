package com.cursorpractice.app.web.form;

import com.cursorpractice.app.domain.enums.ContractType;
import com.cursorpractice.app.domain.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectForm {

    @NotNull(message = "取引先は必須です")
    private Long clientId;

    @NotBlank(message = "案件名は必須です")
    @Size(max = 200, message = "案件名は200文字以内で入力してください")
    private String name;

    private String description;

    @NotNull(message = "ステータスは必須です")
    private ProjectStatus status = ProjectStatus.PROSPECT;

    @NotNull(message = "契約形態は必須です")
    private ContractType contractType = ContractType.HOURLY;

    private BigDecimal hourlyRate;
    private BigDecimal fixedAmount;
    private LocalDate startDate;
    private LocalDate endDate;

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public void setContractType(ContractType contractType) {
        this.contractType = contractType;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getFixedAmount() {
        return fixedAmount;
    }

    public void setFixedAmount(BigDecimal fixedAmount) {
        this.fixedAmount = fixedAmount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
