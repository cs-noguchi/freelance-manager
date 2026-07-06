package com.cursorpractice.app.service.project;

import com.cursorpractice.app.common.exception.BusinessException;
import com.cursorpractice.app.common.exception.ResourceNotFoundException;
import com.cursorpractice.app.domain.entity.Client;
import com.cursorpractice.app.domain.entity.Project;
import com.cursorpractice.app.domain.enums.ContractType;
import com.cursorpractice.app.domain.enums.ProjectStatus;
import com.cursorpractice.app.domain.repository.ClientRepository;
import com.cursorpractice.app.domain.repository.ProjectRepository;
import com.cursorpractice.app.web.form.ProjectForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;

    public ProjectService(ProjectRepository projectRepository, ClientRepository clientRepository) {
        this.projectRepository = projectRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public Page<Project> findAll(ProjectStatus status, Long clientId, Pageable pageable) {
        if (status != null && clientId != null) {
            return projectRepository.findByDeletedFalseAndStatusAndClientId(status, clientId, pageable);
        }
        if (status != null) {
            return projectRepository.findByDeletedFalseAndStatus(status, pageable);
        }
        if (clientId != null) {
            return projectRepository.findByDeletedFalseAndClientId(clientId, pageable);
        }
        return projectRepository.findByDeletedFalse(pageable);
    }

    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("案件が見つかりません: id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Project> findByClientId(Long clientId) {
        return projectRepository.findActiveByClientId(clientId);
    }

    public Project create(ProjectForm form) {
        Client client = findActiveClient(form.getClientId());
        validateContract(form);
        Project project = new Project();
        project.setClient(client);
        applyForm(project, form);
        Project saved = projectRepository.save(project);
        log.info("Created project: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public Project update(Long id, ProjectForm form) {
        Project project = findById(id);
        Client client = findActiveClient(form.getClientId());
        validateContract(form);
        project.setClient(client);
        applyForm(project, form);
        Project saved = projectRepository.save(project);
        log.info("Updated project: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public void delete(Long id) {
        Project project = findById(id);
        project.markDeleted();
        projectRepository.save(project);
        log.info("Deleted project: id={}, name={}", project.getId(), project.getName());
    }

    private Client findActiveClient(Long clientId) {
        return clientRepository.findById(clientId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("取引先が見つかりません: id=" + clientId));
    }

    private void validateContract(ProjectForm form) {
        if (form.getContractType() == ContractType.HOURLY && form.getHourlyRate() == null) {
            throw new BusinessException("時間単価契約の場合、時間単価は必須です。");
        }
        if (form.getContractType() == ContractType.FIXED && form.getFixedAmount() == null) {
            throw new BusinessException("固定額契約の場合、固定額は必須です。");
        }
    }

    private void applyForm(Project project, ProjectForm form) {
        project.setName(form.getName());
        project.setDescription(form.getDescription());
        project.setStatus(form.getStatus());
        project.setContractType(form.getContractType());
        project.setHourlyRate(form.getHourlyRate());
        project.setFixedAmount(form.getFixedAmount());
        project.setStartDate(form.getStartDate());
        project.setEndDate(form.getEndDate());
    }
}
