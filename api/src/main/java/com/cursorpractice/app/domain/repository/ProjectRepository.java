package com.cursorpractice.app.domain.repository;

import com.cursorpractice.app.domain.entity.Project;
import com.cursorpractice.app.domain.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = "client")
    Page<Project> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = "client")
    Page<Project> findByDeletedFalseAndStatus(ProjectStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "client")
    Page<Project> findByDeletedFalseAndClientId(Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = "client")
    Page<Project> findByDeletedFalseAndStatusAndClientId(
            ProjectStatus status, Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = "client")
    Optional<Project> findByIdAndDeletedFalse(Long id);

    @Query("SELECT p FROM Project p JOIN FETCH p.client WHERE p.deleted = false AND p.client.id = :clientId")
    List<Project> findActiveByClientId(@Param("clientId") Long clientId);

    long countByDeletedFalseAndStatus(ProjectStatus status);
}
