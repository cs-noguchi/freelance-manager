package com.cursorpractice.app.web.controller;

import com.cursorpractice.app.domain.entity.TimeEntry;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.service.timeentry.TimeEntryService;
import com.cursorpractice.app.web.form.TimeEntryForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/time-entries")
public class TimeEntryController {

    private final TimeEntryService timeEntryService;
    private final ProjectService projectService;

    public TimeEntryController(TimeEntryService timeEntryService, ProjectService projectService) {
        this.timeEntryService = timeEntryService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "workDate", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        Page<TimeEntry> entries = timeEntryService.findAll(projectId, from, to, pageable);
        model.addAttribute("entries", entries);
        model.addAttribute("projects", projectService.findAll(null, null, Pageable.unpaged()).getContent());
        model.addAttribute("selectedProjectId", projectId);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "timeentry/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long projectId, Model model) {
        TimeEntryForm form = new TimeEntryForm();
        if (projectId != null) {
            form.setProjectId(projectId);
        }
        prepareFormModel(model, form, null, "工数登録");
        return "timeentry/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("timeEntryForm") TimeEntryForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, form, null, "工数登録");
            return "timeentry/form";
        }
        TimeEntry entry = timeEntryService.create(form);
        return "redirect:/time-entries/" + entry.getId() + "/edit?created=true";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TimeEntry entry = timeEntryService.findById(id);
        prepareFormModel(model, toForm(entry), id, "工数編集");
        return "timeentry/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("timeEntryForm") TimeEntryForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, form, id, "工数編集");
            return "timeentry/form";
        }
        timeEntryService.update(id, form);
        return "redirect:/time-entries";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        timeEntryService.delete(id);
        redirectAttributes.addFlashAttribute("message", "工数を削除しました。");
        return "redirect:/time-entries";
    }

    private void prepareFormModel(Model model, TimeEntryForm form, Long entryId, String pageTitle) {
        model.addAttribute("timeEntryForm", form);
        model.addAttribute("entryId", entryId);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("projects", projectService.findAll(null, null, Pageable.unpaged()).getContent());
    }

    private TimeEntryForm toForm(TimeEntry entry) {
        TimeEntryForm form = new TimeEntryForm();
        form.setProjectId(entry.getProject().getId());
        form.setWorkDate(entry.getWorkDate());
        form.setHours(entry.getHours());
        form.setDescription(entry.getDescription());
        form.setBillable(entry.isBillable());
        return form;
    }
}
