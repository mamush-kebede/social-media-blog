package com.social.backend.service;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import com.social.backend.model.Account;
import com.social.backend.model.Comment;
import com.social.backend.model.Message;
import com.social.backend.repository.AccountRepository;
import com.social.backend.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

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
                || message.getMessage_text().length() > 255
                || message.getPosted_by() == null) {
            return null;
        }

        Account author = accountRepository.findById(message.getPosted_by());
        if (author == null) {
            return null;
        }

        message.setMessage_text(message.getMessage_text().trim());
        if (message.getTime_posted_epoch() == null) {
            message.setTime_posted_epoch(System.currentTimeMillis() / 1000L);
        }

        Message saved = messageRepository.save(message);
        saved.setUsername(author.getUsername());
        return saved;
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Message getMessageById(Integer messageId) {
        return messageRepository.findById(messageId);
    }
     public List<Message> getFollowingMessages(Integer followerId) {
        return messageRepository.findFollowingMessages(followerId);
    }

    public List<Message> searchMessages(String query) {
        if (query == null || query.isBlank()) {
            return messageRepository.findAll();
        }
        return messageRepository.searchMessages(query);
    }

    public List<Map<String, Object>> getTrendingHashtags() {
        List<String> texts = messageRepository.findAllMessageTexts();
        Map<String, Integer> counts = new HashMap<>();
        Pattern hashtagPattern = Pattern.compile("#([a-zA-Z0-9_]+)");

        for (String text : texts) {
            if (text == null) continue;
            Matcher matcher = hashtagPattern.matcher(text);
            while (matcher.find()) {
                String tag = "#" + matcher.group(1).toLowerCase();
                counts.put(tag, counts.getOrDefault(tag, 0) + 1);
            }
        }

        return counts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(6)
                .map(entry -> Map.<String, Object>of(
                        "tag", entry.getKey(),
                        "count", entry.getValue()
                ))
                .collect(Collectors.toList());
    }
     // --- Bookmarks ---

    public Map<String, Object> toggleBookmark(Integer messageId, Integer accountId) {
        if (messageId == null || accountId == null
                || messageRepository.findById(messageId) == null
                || accountRepository.findById(accountId) == null) {
            return null;
        }
        return messageRepository.toggleBookmark(messageId, accountId);
    }

    public List<Integer> getBookmarkedMessageIds(Integer accountId) {
        return messageRepository.getBookmarkedMessageIdsByAccount(accountId);
    }

    public List<Message> getBookmarkedMessages(Integer accountId) {
        return messageRepository.findBookmarkedMessages(accountId);
    }
    public Integer updateMessage(Integer messageId, String newText) {
        if (newText == null || newText.isBlank() || newText.length() > 255) {
            return null;
        }
        if (messageRepository.findById(messageId) == null) {
            return null;
        }
        return messageRepository.updateMessageText(messageId, newText.trim());
    }

    public Integer deleteMessage(Integer messageId) {
        if (messageRepository.findById(messageId) == null) {
            return null;
        }
        return messageRepository.deleteById(messageId);
    }

    public List<Message> getMessagesByAccountId(Integer accountId) {
        return messageRepository.findByPostedBy(accountId);
    }

    // --- Likes & Comments ---

    public Map<String, Object> toggleLike(Integer messageId, Integer accountId) {
        if (messageId == null || accountId == null
                || messageRepository.findById(messageId) == null
                || accountRepository.findById(accountId) == null) {
            return null;
        }
        return messageRepository.toggleLike(messageId, accountId);
    }

    public List<Integer> getLikedMessageIds(Integer accountId) {
        return messageRepository.getLikedMessageIdsByAccount(accountId);
    }

    public Comment addComment(Integer messageId, Comment comment) {
        if (messageId == null || comment.getPosted_by() == null
                || comment.getComment_text() == null || comment.getComment_text().isBlank()
                || comment.getComment_text().length() > 255) {
            return null;
        }
        if (messageRepository.findById(messageId) == null) {
            return null;
        }
        Account author = accountRepository.findById(comment.getPosted_by());
        if (author == null) {
            return null;
        }

        comment.setMessage_id(messageId);
        comment.setComment_text(comment.getComment_text().trim());
        if (comment.getTime_posted_epoch() == null) {
            comment.setTime_posted_epoch(System.currentTimeMillis() / 1000L);
        }

        Comment saved = messageRepository.addComment(comment);
        saved.setUsername(author.getUsername());
        return saved;
    }

    public List<Comment> getCommentsByMessageId(Integer messageId) {
        return messageRepository.findCommentsByMessageId(messageId);
    }
}