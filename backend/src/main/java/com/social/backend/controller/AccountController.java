package com.social.backend.controller;

import com.social.backend.model.Account;
import com.social.backend.repository.AccountRepository;
import com.social.backend.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AccountController {

    private final AccountRepository accountRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AccountController(AccountRepository accountRepository, JwtUtil jwtUtil) {
        this.accountRepository = accountRepository;
        this.jwtUtil = jwtUtil;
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
        account.setPassword(passwordEncoder.encode(account.getPassword()));

        Account saved = accountRepository.save(account);
        String token = jwtUtil.generateToken(saved.getAccount_id(), saved.getUsername());

        return ResponseEntity.ok(Map.of(
                "account_id", saved.getAccount_id(),
                "username", saved.getUsername(),
                "token", token
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Account account) {
        if (account.getUsername() == null || account.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials."));
        }

        Account existing = accountRepository.findByUsername(account.getUsername().trim());
        if (existing == null || !passwordEncoder.matches(account.getPassword(), existing.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid username or password."));
        }

        String token = jwtUtil.generateToken(existing.getAccount_id(), existing.getUsername());

        return ResponseEntity.ok(Map.of(
                "account_id", existing.getAccount_id(),
                "username", existing.getUsername(),
                "token", token
        ));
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

        String hashedPassword = passwordEncoder.encode(newPassword);
        boolean success = accountRepository.resetPasswordWithToken(token.trim(), hashedPassword);
        if (!success) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired reset token."));
        }

        return ResponseEntity.ok(Map.of("message", "Password updated successfully. You can now sign in."));
    }
     @GetMapping("/accounts/{accountId}/profile")
    public ResponseEntity<?> getUserProfile(
            @PathVariable int accountId,
            @RequestParam(required = false) Integer viewerId) {
        Account target = accountRepository.findById(accountId);
        if (target == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found."));
        }

        boolean isFollowing = viewerId != null && accountRepository.isFollowing(viewerId, accountId);

        return ResponseEntity.ok(Map.of(
                "account_id", target.getAccount_id(),
                "username", target.getUsername(),
                "postCount", accountRepository.getPostCount(accountId),
                "followerCount", accountRepository.getFollowerCount(accountId),
                "followingCount", accountRepository.getFollowingCount(accountId),
                "isFollowing", isFollowing
        ));
    }

    @PostMapping("/accounts/{accountId}/follow")
    public ResponseEntity<?> toggleFollow(
            @PathVariable int accountId,
            HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        if (authId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentication required."));
        }
        if (authId == accountId) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "You cannot follow yourself."));
        }
        if (accountRepository.findById(accountId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Target user not found."));
        }

        boolean following = accountRepository.toggleFollow(authId, accountId);
        int followerCount = accountRepository.getFollowerCount(accountId);

        return ResponseEntity.ok(Map.of(
                "following", following,
                "followerCount", followerCount
        ));
    }

    @DeleteMapping("/accounts/{accountId}")
    public ResponseEntity<?> deleteAccount(@PathVariable int accountId, HttpServletRequest request) {
        Integer authId = (Integer) request.getAttribute("authenticatedAccountId");
        if (authId == null || authId != accountId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You can only delete your own account."));
        }

        boolean deleted = accountRepository.deleteAccountById(accountId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Account not found."));
        }
        return ResponseEntity.ok(Map.of("message", "Account and all associated posts deleted."));
    }
}