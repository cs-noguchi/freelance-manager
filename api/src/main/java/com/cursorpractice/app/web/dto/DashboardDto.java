package com.cursorpractice.app.web.dto;

import java.math.BigDecimal;

public record DashboardDto(
        BigDecimal monthlyRevenue,
        BigDecimal unpaidAmount,
        long activeProjectCount,
        BigDecimal monthlyHours
) {
}
