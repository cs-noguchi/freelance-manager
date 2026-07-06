package com.cursorpractice.app.web.controller;

import com.cursorpractice.app.domain.entity.Invoice;
import com.cursorpractice.app.domain.enums.InvoiceStatus;
import com.cursorpractice.app.service.invoice.InvoiceService;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.web.form.InvoiceForm;
import com.cursorpractice.app.web.form.InvoiceItemForm;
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

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ProjectService projectService;

    public InvoiceController(InvoiceService invoiceService, ProjectService projectService) {
        this.invoiceService = invoiceService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) InvoiceStatus status,
            @PageableDefault(size = 20, sort = "issueDate", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        Page<Invoice> invoices = invoiceService.findAll(status, pageable);
        model.addAttribute("invoices", invoices);
        model.addAttribute("statuses", InvoiceStatus.values());
        model.addAttribute("selectedStatus", status);
        return "invoice/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long projectId, Model model) {
        InvoiceForm form = new InvoiceForm();
        if (projectId != null) {
            form.setProjectId(projectId);
        }
        ensureItemRows(form);
        prepareFormModel(model, form, null, "請求登録");
        return "invoice/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("invoiceForm") InvoiceForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            ensureItemRows(form);
            prepareFormModel(model, form, null, "請求登録");
            return "invoice/form";
        }
        Invoice invoice = invoiceService.create(form);
        return "redirect:/invoices/" + invoice.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Invoice invoice = invoiceService.findById(id);
        model.addAttribute("invoice", invoice);
        return "invoice/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Invoice invoice = invoiceService.findById(id);
        InvoiceForm form = toForm(invoice);
        ensureItemRows(form);
        prepareFormModel(model, form, id, "請求編集");
        return "invoice/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("invoiceForm") InvoiceForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            ensureItemRows(form);
            prepareFormModel(model, form, id, "請求編集");
            return "invoice/form";
        }
        invoiceService.update(id, form);
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        invoiceService.delete(id);
        redirectAttributes.addFlashAttribute("message", "請求を削除しました。");
        return "redirect:/invoices";
    }

    @PostMapping("/{id}/issue")
    public String issue(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        invoiceService.issue(id);
        redirectAttributes.addFlashAttribute("message", "請求を発行しました。");
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/{id}/paid")
    public String markPaid(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        invoiceService.markPaid(id);
        redirectAttributes.addFlashAttribute("message", "入金済に更新しました。");
        return "redirect:/invoices/" + id;
    }

    private void prepareFormModel(Model model, InvoiceForm form, Long invoiceId, String pageTitle) {
        model.addAttribute("invoiceForm", form);
        model.addAttribute("invoiceId", invoiceId);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("projects", projectService.findAll(null, null, Pageable.unpaged()).getContent());
    }

    private void ensureItemRows(InvoiceForm form) {
        if (form.getItems() == null) {
            form.setItems(new ArrayList<>());
        }
        while (form.getItems().size() < 3) {
            form.getItems().add(new InvoiceItemForm());
        }
    }

    private InvoiceForm toForm(Invoice invoice) {
        InvoiceForm form = new InvoiceForm();
        form.setProjectId(invoice.getProject().getId());
        form.setIssueDate(invoice.getIssueDate());
        form.setDueDate(invoice.getDueDate());
        form.setTaxRate(invoice.getTaxRate());
        form.setNote(invoice.getNote());
        List<InvoiceItemForm> items = invoice.getItems().stream().map(item -> {
            InvoiceItemForm itemForm = new InvoiceItemForm();
            itemForm.setDescription(item.getDescription());
            itemForm.setQuantity(item.getQuantity());
            itemForm.setUnitPrice(item.getUnitPrice());
            return itemForm;
        }).toList();
        form.setItems(new ArrayList<>(items));
        return form;
    }
}
