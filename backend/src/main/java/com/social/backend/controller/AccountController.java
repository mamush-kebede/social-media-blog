package com.social.backend.controller;

import com.social.backend.model.Account;
import com.social.backend.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AccountController {

    private final AccountRepository accountRepository;

    public AccountController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Account account) {
        if (account.getUsername() == null || account.getUsername().isBlank()
                || account.getPassword() == null || account.getPassword().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username required and password must be at least 4 characters."));
        }

        if (accountRepository.findByUsername(account.getUsername().trim()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username already exists."));
        }

        account.setUsername(account.getUsername().trim());
        Account saved = accountRepository.save(account);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Account account) {
        if (account.getUsername() == null || account.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials."));
        }

        Account existing = accountRepository.findByUsername(account.getUsername().trim());
        if (existing == null || !existing.getPassword().equals(account.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid username or password."));
        }

        return ResponseEntity.ok(existing);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username is required."));
        }

        String token = UUID.randomUUID().toString();
        long expiry = System.currentTimeMillis() + (15 * 60 * 1000); // 15 minutes

        int updated = accountRepository.saveResetToken(username.trim(), token, expiry);
        if (updated == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Account not found."));
        }

        return ResponseEntity.ok(Map.of(
                "message", "Reset token generated (valid for 15 minutes).",
                "resetToken", token
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> payload) {
        String token = payload.get("token");
        String newPassword = payload.get("newPassword");

        if (token == null || token.isBlank() || newPassword == null || newPassword.length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("message", "Valid token and password (min 4 chars) required."));
        }

        boolean success = accountRepository.resetPasswordWithToken(token.trim(), newPassword);
        if (!success) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired reset token."));
        }

        return ResponseEntity.ok(Map.of("message", "Password updated successfully. You can now sign in."));
    }
     @DeleteMapping("/accounts/{accountId}")
    public ResponseEntity<?> deleteAccount(@PathVariable int accountId) {
        boolean deleted = accountRepository.deleteAccountById(accountId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Account not found."));
        }
        return ResponseEntity.ok(Map.of("message", "Account and all associated posts deleted."));
    }
}