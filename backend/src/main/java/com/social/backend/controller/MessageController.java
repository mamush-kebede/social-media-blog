package com.social.backend.controller;

import com.social.backend.model.Comment;
import com.social.backend.model.Message;
import com.social.backend.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/messages")
    public ResponseEntity<Message> createMessage(@RequestBody Message message, HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        message.setPosted_by(authId);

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

     @GetMapping("/messages/following")
    public ResponseEntity<List<Message>> getFollowingMessages(@RequestParam("accountId") Integer accountId) {
        return ResponseEntity.ok(messageService.getFollowingMessages(accountId));
    }
      @GetMapping("/messages/search")
    public ResponseEntity<List<Message>> searchMessages(@RequestParam("q") String query) {
        return ResponseEntity.ok(messageService.searchMessages(query));
    }

    @GetMapping("/messages/trending")
    public ResponseEntity<List<Map<String, Object>>> getTrendingHashtags() {
        return ResponseEntity.ok(messageService.getTrendingHashtags());
    }
     // --- Bookmarks Endpoints ---

    @PostMapping("/messages/{message_id}/bookmark")
    public ResponseEntity<?> toggleBookmark(
            @PathVariable("message_id") Integer messageId,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        Map<String, Object> result = messageService.toggleBookmark(messageId, authId);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Invalid message_id or account_id."));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/accounts/{account_id}/bookmarks/ids")
    public ResponseEntity<List<Integer>> getBookmarkedIds(@PathVariable("account_id") Integer accountId) {
        return ResponseEntity.ok(messageService.getBookmarkedMessageIds(accountId));
    }

    @GetMapping("/accounts/{account_id}/bookmarks")
    public ResponseEntity<List<Message>> getBookmarkedMessages(@PathVariable("account_id") Integer accountId) {
        return ResponseEntity.ok(messageService.getBookmarkedMessages(accountId));
    }
    @GetMapping("/messages/{message_id}")
    public ResponseEntity<Message> getMessageById(@PathVariable("message_id") Integer messageId) {
        Message message = messageService.getMessageById(messageId);
        return ResponseEntity.ok(message);
    }

    @PatchMapping("/messages/{message_id}")
    public ResponseEntity<?> updateMessage(
            @PathVariable("message_id") Integer messageId,
            @RequestBody Message message,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        Message existing = messageService.getMessageById(messageId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!existing.getPosted_by().equals(authId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "You can only edit your own posts."));
        }

        Integer rowsUpdated = messageService.updateMessage(messageId, message.getMessage_text());
        if (rowsUpdated == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(rowsUpdated);
    }

    @DeleteMapping("/messages/{message_id}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable("message_id") Integer messageId,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        Message existing = messageService.getMessageById(messageId);
        if (existing == null) {
            return ResponseEntity.ok().build();
        }
        if (!existing.getPosted_by().equals(authId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "You can only delete your own posts."));
        }

        Integer rowsDeleted = messageService.deleteMessage(messageId);
        return ResponseEntity.ok(rowsDeleted);
    }

    @GetMapping("/accounts/{account_id}/messages")
    public ResponseEntity<List<Message>> getMessagesByAccountId(@PathVariable("account_id") Integer accountId) {
        return ResponseEntity.ok(messageService.getMessagesByAccountId(accountId));
    }

    // --- Likes & Comments Endpoints ---

    @PostMapping("/messages/{message_id}/like")
    public ResponseEntity<?> toggleLike(
            @PathVariable("message_id") Integer messageId,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        Map<String, Object> result = messageService.toggleLike(messageId, authId);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Invalid message_id or account_id."));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/accounts/{account_id}/likes")
    public ResponseEntity<List<Integer>> getLikedMessages(@PathVariable("account_id") Integer accountId) {
        return ResponseEntity.ok(messageService.getLikedMessageIds(accountId));
    }

    @GetMapping("/messages/{message_id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable("message_id") Integer messageId) {
        return ResponseEntity.ok(messageService.getCommentsByMessageId(messageId));
    }

    @PostMapping("/messages/{message_id}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable("message_id") Integer messageId,
            @RequestBody Comment comment,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        comment.setPosted_by(authId);

        Comment created = messageService.addComment(messageId, comment);
        if (created == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Comment text must be 1–255 characters with valid user and post."));
        }
        return ResponseEntity.ok(created);
    }
}