package com.social.backend.service;

import com.social.backend.model.Account;
import com.social.backend.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public boolean usernameExists(String username) {
        return accountRepository.findByUsername(username) != null;
    }

    public Account register(Account account) {
        if (account.getUsername() == null || account.getUsername().isBlank()) {
            return null;
        }
        if (account.getPassword() == null || account.getPassword().length() < 4) {
            return null;
        }
        return accountRepository.save(account);
    }

    public Account login(Account account) {
        if (account.getUsername() == null || account.getPassword() == null) {
            return null;
        }
        return accountRepository.findByUsernameAndPassword(account.getUsername(), account.getPassword());
    }
}