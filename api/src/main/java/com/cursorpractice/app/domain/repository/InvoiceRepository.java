package com.cursorpractice.app.domain.repository;

import com.cursorpractice.app.domain.entity.Invoice;
import com.cursorpractice.app.domain.enums.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @EntityGraph(attributePaths = {"project", "project.client"})
    Page<Invoice> findAllByOrderByIssueDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"project", "project.client"})
    Page<Invoice> findByStatusOrderByIssueDateDesc(InvoiceStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"project", "project.client", "items"})
    Optional<Invoice> findWithItemsById(Long id);

    @Query("""
            SELECT COALESCE(SUM(i.totalAmount), 0)
            FROM Invoice i
            WHERE i.status = :status
              AND i.issueDate BETWEEN :from AND :to
            """)
    BigDecimal sumTotalByStatusAndIssueDateBetween(
            @Param("status") InvoiceStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("""
            SELECT COALESCE(SUM(i.totalAmount), 0)
            FROM Invoice i
            WHERE i.status IN :statuses
            """)
    BigDecimal sumTotalByStatuses(@Param("statuses") Iterable<InvoiceStatus> statuses);

    Optional<Invoice> findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(String prefix);

    boolean existsByInvoiceNumber(String invoiceNumber);
}
