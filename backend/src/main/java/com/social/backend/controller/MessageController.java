package com.social.backend.controller;

import com.social.backend.model.Message;
import com.social.backend.service.MessageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/messages")
    public ResponseEntity<Message> createMessage(@RequestBody Message message) {
        Message created = messageService.createMessage(message);
        if (created == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(created);
    }

    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }

    @GetMapping("/messages/{message_id}")
    public ResponseEntity<Message> getMessageById(@PathVariable("message_id") Integer messageId) {
        Message message = messageService.getMessageById(messageId);
        return ResponseEntity.ok(message); // Returns 200 OK with empty body if not found
    }

    @PatchMapping("/messages/{message_id}")
    public ResponseEntity<Integer> updateMessage(
            @PathVariable("message_id") Integer messageId,
            @RequestBody Message message) {
        Integer rowsUpdated = messageService.updateMessage(messageId, message.getMessage_text());
        if (rowsUpdated == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(rowsUpdated);
    }

    @DeleteMapping("/messages/{message_id}")
    public ResponseEntity<Integer> deleteMessage(@PathVariable("message_id") Integer messageId) {
        Integer rowsDeleted = messageService.deleteMessage(messageId);
        if (rowsDeleted == null) {
            return ResponseEntity.ok().build(); // Returns 200 OK with empty body if message didn't exist
        }
        return ResponseEntity.ok(rowsDeleted);
    }

    @GetMapping("/accounts/{account_id}/messages")
    public ResponseEntity<List<Message>> getMessagesByAccountId(@PathVariable("account_id") Integer accountId) {
        return ResponseEntity.ok(messageService.getMessagesByAccountId(accountId));
    }
}