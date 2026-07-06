package com.cursorpractice.app.service.timeentry;

import com.cursorpractice.app.common.exception.ResourceNotFoundException;
import com.cursorpractice.app.domain.entity.Project;
import com.cursorpractice.app.domain.entity.TimeEntry;
import com.cursorpractice.app.domain.repository.TimeEntryRepository;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.web.form.TimeEntryForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
public class TimeEntryService {

    private static final Logger log = LoggerFactory.getLogger(TimeEntryService.class);

    private final TimeEntryRepository timeEntryRepository;
    private final ProjectService projectService;

    public TimeEntryService(TimeEntryRepository timeEntryRepository, ProjectService projectService) {
        this.timeEntryRepository = timeEntryRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public Page<TimeEntry> findAll(Long projectId, LocalDate from, LocalDate to, Pageable pageable) {
        if (projectId != null) {
            return timeEntryRepository.findByProjectIdOrderByWorkDateDesc(projectId, pageable);
        }
        if (from != null && to != null) {
            return timeEntryRepository.findByWorkDateBetweenOrderByWorkDateDesc(from, to, pageable);
        }
        return timeEntryRepository.findAllByOrderByWorkDateDesc(pageable);
    }

    @Transactional(readOnly = true)
    public TimeEntry findById(Long id) {
        return timeEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("工数が見つかりません: id=" + id));
    }

    public TimeEntry create(TimeEntryForm form) {
        Project project = projectService.findById(form.getProjectId());
        TimeEntry entry = new TimeEntry();
        entry.setProject(project);
        applyForm(entry, form);
        TimeEntry saved = timeEntryRepository.save(entry);
        log.info("Created time entry: id={}, projectId={}", saved.getId(), project.getId());
        return saved;
    }

    public TimeEntry update(Long id, TimeEntryForm form) {
        TimeEntry entry = findById(id);
        Project project = projectService.findById(form.getProjectId());
        entry.setProject(project);
        applyForm(entry, form);
        TimeEntry saved = timeEntryRepository.save(entry);
        log.info("Updated time entry: id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        TimeEntry entry = findById(id);
        timeEntryRepository.delete(entry);
        log.info("Deleted time entry: id={}", id);
    }

    private void applyForm(TimeEntry entry, TimeEntryForm form) {
        entry.setWorkDate(form.getWorkDate());
        entry.setHours(form.getHours());
        entry.setDescription(form.getDescription());
        entry.setBillable(form.isBillable());
    }
}
