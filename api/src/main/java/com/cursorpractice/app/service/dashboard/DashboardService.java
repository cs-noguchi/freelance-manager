package com.cursorpractice.app.service.dashboard;

import com.cursorpractice.app.domain.enums.InvoiceStatus;
import com.cursorpractice.app.domain.enums.ProjectStatus;
import com.cursorpractice.app.domain.repository.InvoiceRepository;
import com.cursorpractice.app.domain.repository.ProjectRepository;
import com.cursorpractice.app.domain.repository.TimeEntryRepository;
import com.cursorpractice.app.web.dto.DashboardDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final InvoiceRepository invoiceRepository;
    private final TimeEntryRepository timeEntryRepository;

    public DashboardService(
            ProjectRepository projectRepository,
            InvoiceRepository invoiceRepository,
            TimeEntryRepository timeEntryRepository) {
        this.projectRepository = projectRepository;
        this.invoiceRepository = invoiceRepository;
        this.timeEntryRepository = timeEntryRepository;
    }

    public DashboardDto getDashboard() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        BigDecimal monthlyRevenue = invoiceRepository.sumTotalByStatusAndIssueDateBetween(
                InvoiceStatus.PAID, monthStart, monthEnd);
        BigDecimal unpaidAmount = invoiceRepository.sumTotalByStatuses(
                List.of(InvoiceStatus.ISSUED, InvoiceStatus.OVERDUE));
        long activeProjectCount = projectRepository.countByDeletedFalseAndStatus(ProjectStatus.ACTIVE);
        BigDecimal monthlyHours = timeEntryRepository.sumHoursBetween(monthStart, monthEnd);

        return new DashboardDto(monthlyRevenue, unpaidAmount, activeProjectCount, monthlyHours);
    }
}
