package com.cursorpractice.app.service.client;

import com.cursorpractice.app.domain.entity.Client;
import com.cursorpractice.app.domain.repository.ClientRepository;
import com.cursorpractice.app.web.form.ClientForm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClientServiceIntegrationTest {

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void createAndFindClient() {
        ClientForm form = new ClientForm();
        form.setName("株式会社テスト");
        form.setEmail("test@example.com");

        Client created = clientService.create(form);

        assertThat(created.getId()).isNotNull();
        Client found = clientService.findById(created.getId());
        assertThat(found.getName()).isEqualTo("株式会社テスト");
        assertThat(clientRepository.count()).isPositive();
    }
}
