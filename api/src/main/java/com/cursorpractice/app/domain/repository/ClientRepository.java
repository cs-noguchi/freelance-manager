package com.cursorpractice.app.domain.repository;

import com.cursorpractice.app.domain.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Page<Client> findByDeletedFalseAndNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Client> findByDeletedFalse(Pageable pageable);
}
