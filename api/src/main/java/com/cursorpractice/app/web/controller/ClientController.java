package com.cursorpractice.app.web.controller;

import com.cursorpractice.app.domain.entity.Client;
import com.cursorpractice.app.service.client.ClientService;
import com.cursorpractice.app.service.project.ProjectService;
import com.cursorpractice.app.web.form.ClientForm;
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
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final ProjectService projectService;

    public ClientController(ClientService clientService, ProjectService projectService) {
        this.clientService = clientService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
            Model model) {
        Page<Client> clients = clientService.findAll(keyword, pageable);
        model.addAttribute("clients", clients);
        model.addAttribute("keyword", keyword);
        return "client/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("clientForm", new ClientForm());
        model.addAttribute("pageTitle", "取引先登録");
        return "client/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("clientForm") ClientForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "取引先登録");
            return "client/form";
        }
        Client client = clientService.create(form);
        return "redirect:/clients/" + client.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Client client = clientService.findById(id);
        model.addAttribute("client", client);
        model.addAttribute("projects", projectService.findByClientId(id));
        return "client/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Client client = clientService.findById(id);
        ClientForm form = toForm(client);
        model.addAttribute("clientForm", form);
        model.addAttribute("clientId", id);
        model.addAttribute("pageTitle", "取引先編集");
        return "client/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("clientForm") ClientForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clientId", id);
            model.addAttribute("pageTitle", "取引先編集");
            return "client/form";
        }
        clientService.update(id, form);
        return "redirect:/clients/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clientService.delete(id);
        redirectAttributes.addFlashAttribute("message", "取引先を削除しました。");
        return "redirect:/clients";
    }

    private ClientForm toForm(Client client) {
        ClientForm form = new ClientForm();
        form.setName(client.getName());
        form.setContactName(client.getContactName());
        form.setEmail(client.getEmail());
        form.setPhone(client.getPhone());
        form.setAddress(client.getAddress());
        form.setNote(client.getNote());
        return form;
    }
}
