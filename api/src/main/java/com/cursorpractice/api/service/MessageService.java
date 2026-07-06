package com.cursorpractice.api.service;

import com.cursorpractice.api.model.Message;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MessageService {

    private final Map<Long, Message> messages = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public MessageService() {
        create("Hello Cursor");
    }

    public List<Message> findAll() {
        return new ArrayList<>(messages.values());
    }

    public Message findById(Long id) {
        Message message = messages.get(id);
        if (message == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found: " + id);
        }
        return message;
    }

    public Message create(String text) {
        Long id = nextId.getAndIncrement();
        Message message = new Message(id, text);
        messages.put(id, message);
        return message;
    }

    public Message update(Long id, String text) {
        findById(id);
        Message updated = new Message(id, text);
        messages.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (messages.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found: " + id);
        }
    }
}
