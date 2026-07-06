package com.cursorpractice.app.service.client;

import com.cursorpractice.app.common.exception.ResourceNotFoundException;
import com.cursorpractice.app.domain.entity.Client;
import com.cursorpractice.app.domain.repository.ClientRepository;
import com.cursorpractice.app.web.form.ClientForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public Page<Client> findAll(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return clientRepository.findByDeletedFalse(pageable);
        }
        return clientRepository.findByDeletedFalseAndNameContainingIgnoreCase(keyword.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return clientRepository.findById(id)
                .filter(client -> !client.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("取引先が見つかりません: id=" + id));
    }

    public Client create(ClientForm form) {
        Client client = new Client();
        applyForm(client, form);
        Client saved = clientRepository.save(client);
        log.info("Created client: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public Client update(Long id, ClientForm form) {
        Client client = findById(id);
        applyForm(client, form);
        Client saved = clientRepository.save(client);
        log.info("Updated client: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public void delete(Long id) {
        Client client = findById(id);
        client.markDeleted();
        clientRepository.save(client);
        log.info("Deleted client: id={}, name={}", client.getId(), client.getName());
    }

    private void applyForm(Client client, ClientForm form) {
        client.setName(form.getName());
        client.setContactName(form.getContactName());
        client.setEmail(form.getEmail());
        client.setPhone(form.getPhone());
        client.setAddress(form.getAddress());
        client.setNote(form.getNote());
    }
}
