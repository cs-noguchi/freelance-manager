package com.cursorpractice.app.domain.repository;

import com.cursorpractice.app.domain.entity.TimeEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    @EntityGraph(attributePaths = {"project", "project.client"})
    Page<TimeEntry> findAllByOrderByWorkDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"project", "project.client"})
    Page<TimeEntry> findByProjectIdOrderByWorkDateDesc(Long projectId, Pageable pageable);

    @EntityGraph(attributePaths = {"project", "project.client"})
    Page<TimeEntry> findByWorkDateBetweenOrderByWorkDateDesc(
            LocalDate from, LocalDate to, Pageable pageable);

    @EntityGraph(attributePaths = {"project", "project.client"})
    Optional<TimeEntry> findById(Long id);

    @Query("""
            SELECT COALESCE(SUM(t.hours), 0)
            FROM TimeEntry t
            WHERE t.workDate BETWEEN :from AND :to
            """)
    BigDecimal sumHoursBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
