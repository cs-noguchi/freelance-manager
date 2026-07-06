package com.cursorpractice.app.web.controller;

import com.cursorpractice.app.domain.entity.Project;
import com.cursorpractice.app.domain.enums.ContractType;
import com.cursorpractice.app.domain.enums.ProjectStatus;
import com.cursorpractice.app.service.client.ClientService;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.service.timeentry.TimeEntryService;
import com.cursorpractice.app.web.form.ProjectForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ClientService clientService;
    private final TimeEntryService timeEntryService;

    public ProjectController(
            ProjectService projectService,
            ClientService clientService,
            TimeEntryService timeEntryService) {
        this.projectService = projectService;
        this.clientService = clientService;
        this.timeEntryService = timeEntryService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) Long clientId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        Page<Project> projects = projectService.findAll(status, clientId, pageable);
        model.addAttribute("projects", projects);
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedClientId", clientId);
        model.addAttribute("clients", clientService.findAll(null, Pageable.unpaged()).getContent());
        return "project/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long clientId, Model model) {
        ProjectForm form = new ProjectForm();
        if (clientId != null) {
            form.setClientId(clientId);
        }
        prepareFormModel(model, form, null, "案件登録");
        return "project/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("projectForm") ProjectForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, form, null, "案件登録");
            return "project/form";
        }
        Project project = projectService.create(form);
        return "redirect:/projects/" + project.getId();
    }

    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "workDate", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        Project project = projectService.findById(id);
        model.addAttribute("project", project);
        model.addAttribute("timeEntries", timeEntryService.findAll(id, null, null, pageable));
        return "project/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        prepareFormModel(model, toForm(project), id, "案件編集");
        return "project/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("projectForm") ProjectForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, form, id, "案件編集");
            return "project/form";
        }
        projectService.update(id, form);
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        projectService.delete(id);
        redirectAttributes.addFlashAttribute("message", "案件を削除しました。");
        return "redirect:/projects";
    }

    private void prepareFormModel(Model model, ProjectForm form, Long projectId, String pageTitle) {
        model.addAttribute("projectForm", form);
        model.addAttribute("projectId", projectId);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("clients", clientService.findAll(null, Pageable.unpaged()).getContent());
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("contractTypes", ContractType.values());
    }

    private ProjectForm toForm(Project project) {
        ProjectForm form = new ProjectForm();
        form.setClientId(project.getClient().getId());
        form.setName(project.getName());
        form.setDescription(project.getDescription());
        form.setStatus(project.getStatus());
        form.setContractType(project.getContractType());
        form.setHourlyRate(project.getHourlyRate());
        form.setFixedAmount(project.getFixedAmount());
        form.setStartDate(project.getStartDate());
        form.setEndDate(project.getEndDate());
        return form;
    }
}
