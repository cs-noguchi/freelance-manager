package com.cursorpractice.app.service.invoice;

import com.cursorpractice.app.common.exception.BusinessException;
import com.cursorpractice.app.common.exception.ResourceNotFoundException;
import com.cursorpractice.app.domain.entity.Invoice;
import com.cursorpractice.app.domain.entity.InvoiceItem;
import com.cursorpractice.app.domain.entity.Project;
import com.cursorpractice.app.domain.enums.InvoiceStatus;
import com.cursorpractice.app.domain.repository.InvoiceRepository;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.web.form.InvoiceForm;
import com.cursorpractice.app.web.form.InvoiceItemForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);
    private static final DateTimeFormatter NUMBER_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private final InvoiceRepository invoiceRepository;
    private final ProjectService projectService;

    public InvoiceService(InvoiceRepository invoiceRepository, ProjectService projectService) {
        this.invoiceRepository = invoiceRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public Page<Invoice> findAll(InvoiceStatus status, Pageable pageable) {
        if (status != null) {
            return invoiceRepository.findByStatusOrderByIssueDateDesc(status, pageable);
        }
        return invoiceRepository.findAllByOrderByIssueDateDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Invoice findById(Long id) {
        return invoiceRepository.findWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("請求が見つかりません: id=" + id));
    }

    public Invoice create(InvoiceForm form) {
        Project project = projectService.findById(form.getProjectId());
        Invoice invoice = new Invoice();
        invoice.setProject(project);
        invoice.setInvoiceNumber(generateInvoiceNumber(form.getIssueDate()));
        invoice.setStatus(InvoiceStatus.DRAFT);
        applyForm(invoice, form);
        recalculateTotals(invoice);
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Created invoice: id={}, number={}", saved.getId(), saved.getInvoiceNumber());
        return saved;
    }

    public Invoice update(Long id, InvoiceForm form) {
        Invoice invoice = findById(id);
        ensureDraft(invoice);
        Project project = projectService.findById(form.getProjectId());
        invoice.setProject(project);
        applyForm(invoice, form);
        recalculateTotals(invoice);
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Updated invoice: id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        Invoice invoice = findById(id);
        ensureDraft(invoice);
        invoiceRepository.delete(invoice);
        log.info("Deleted invoice: id={}", id);
    }

    public Invoice issue(Long id) {
        Invoice invoice = findById(id);
        ensureDraft(invoice);
        if (invoice.getItems().isEmpty()) {
            throw new BusinessException("明細がない請求は発行できません。");
        }
        invoice.setStatus(InvoiceStatus.ISSUED);
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Issued invoice: id={}", saved.getId());
        return saved;
    }

    public Invoice markPaid(Long id) {
        Invoice invoice = findById(id);
        if (invoice.getStatus() != InvoiceStatus.ISSUED && invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw new BusinessException("発行済または期限超過の請求のみ入金済にできます。");
        }
        invoice.setStatus(InvoiceStatus.PAID);
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Marked invoice as paid: id={}", saved.getId());
        return saved;
    }

    private void ensureDraft(Invoice invoice) {
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new BusinessException("下書き状態の請求のみ編集・削除できます。");
        }
    }

    private void applyForm(Invoice invoice, InvoiceForm form) {
        invoice.setIssueDate(form.getIssueDate());
        invoice.setDueDate(form.getDueDate());
        invoice.setTaxRate(form.getTaxRate());
        invoice.setNote(form.getNote());
        invoice.clearItems();
        List<InvoiceItemForm> itemForms = form.getItems();
        if (itemForms != null) {
            for (int i = 0; i < itemForms.size(); i++) {
                InvoiceItemForm itemForm = itemForms.get(i);
                if (itemForm.getDescription() == null || itemForm.getDescription().isBlank()) {
                    continue;
                }
                InvoiceItem item = new InvoiceItem();
                item.setDescription(itemForm.getDescription().trim());
                item.setQuantity(itemForm.getQuantity() != null ? itemForm.getQuantity() : BigDecimal.ONE);
                item.setUnitPrice(itemForm.getUnitPrice() != null ? itemForm.getUnitPrice() : BigDecimal.ZERO);
                item.setAmount(item.getQuantity().multiply(item.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
                item.setSortOrder(i);
                invoice.addItem(item);
            }
        }
    }

    private void recalculateTotals(Invoice invoice) {
        BigDecimal subtotal = invoice.getItems().stream()
                .map(InvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxRate = invoice.getTaxRate() != null ? invoice.getTaxRate() : BigDecimal.ZERO;
        BigDecimal taxAmount = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(subtotal.add(taxAmount));
    }

    private String generateInvoiceNumber(LocalDate issueDate) {
        LocalDate date = issueDate != null ? issueDate : LocalDate.now();
        String prefix = "INV-" + date.format(NUMBER_FORMAT) + "-";
        return invoiceRepository.findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(prefix)
                .map(last -> {
                    String seq = last.getInvoiceNumber().substring(prefix.length());
                    int next = Integer.parseInt(seq) + 1;
                    return prefix + String.format("%03d", next);
                })
                .orElse(prefix + "001");
    }
}
