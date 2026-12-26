package com.social.backend.service;

import com.social.backend.model.Message;
import com.social.backend.repository.AccountRepository;
import com.social.backend.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final AccountRepository accountRepository;

    public MessageService(MessageRepository messageRepository, AccountRepository accountRepository) {
        this.messageRepository = messageRepository;
        this.accountRepository = accountRepository;
    }

    public Message createMessage(Message message) {
        if (message.getMessage_text() == null || message.getMessage_text().isBlank()
                || message.getMessage_text().length() > 255) {
            return null;
        }
        if (message.getPosted_by() == null || accountRepository.findById(message.getPosted_by()) == null) {
            return null;
        }
        if (message.getTime_posted_epoch() == null) {
            message.setTime_posted_epoch(Instant.now().toEpochMilli());
        }
        return messageRepository.save(message);
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Message getMessageById(Integer messageId) {
        return messageRepository.findById(messageId);
    }

    public List<Message> getMessagesByAccountId(Integer accountId) {
        return messageRepository.findByPostedBy(accountId);
    }

    public Integer updateMessage(Integer messageId, String newText) {
        if (newText == null || newText.isBlank() || newText.length() > 255) {
            return null;
        }
        if (messageRepository.findById(messageId) == null) {
            return null;
        }
        return messageRepository.updateMessageText(messageId, newText);
    }

    public Integer deleteMessage(Integer messageId) {
        if (messageRepository.findById(messageId) == null) {
            return null;
        }
        return messageRepository.deleteById(messageId);
    }
}