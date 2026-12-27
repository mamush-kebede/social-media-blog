package com.social.backend.repository;

import com.social.backend.model.Account;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Account> accountRowMapper = (rs, rowNum) -> {
        Account account = new Account();
        account.setAccount_id(rs.getInt("account_id"));
        account.setUsername(rs.getString("username"));
        account.setPassword(rs.getString("password"));
        return account;
    };
    // --- Follow System & Profile Stats ---

public boolean toggleFollow(int followerId, int followingId) {
    if (followerId == followingId) {
        return false;
    }
    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Follow WHERE follower_id = ? AND following_id = ?",
            Integer.class, followerId, followingId
    );
    if (count != null && count > 0) {
        jdbcTemplate.update("DELETE FROM Follow WHERE follower_id = ? AND following_id = ?", followerId, followingId);
        return false; // now unfollowed
    } else {
        jdbcTemplate.update("INSERT INTO Follow (follower_id, following_id) VALUES (?, ?)", followerId, followingId);
        return true; // now following
    }
}

public boolean isFollowing(int followerId, int followingId) {
    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Follow WHERE follower_id = ? AND following_id = ?",
            Integer.class, followerId, followingId
    );
    return count != null && count > 0;
}

public int getFollowerCount(int accountId) {
    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Follow WHERE following_id = ?",
            Integer.class, accountId
    );
    return count != null ? count : 0;
}

public int getFollowingCount(int accountId) {
    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Follow WHERE follower_id = ?",
            Integer.class, accountId
    );
    return count != null ? count : 0;
}

public int getPostCount(int accountId) {
    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Message WHERE posted_by = ?",
            Integer.class, accountId
    );
    return count != null ? count : 0;
}

    public Account save(Account account) {
        String sql = "INSERT INTO Account (username, password) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, account.getUsername());
            ps.setString(2, account.getPassword());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            account.setAccount_id(keyHolder.getKey().intValue());
        }
        return account;
    }

    public Account findByUsername(String username) {
        String sql = "SELECT * FROM Account WHERE username = ?";
        try {
            return jdbcTemplate.queryForObject(sql, accountRowMapper, username);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Account findById(Integer accountId) {
        String sql = "SELECT * FROM Account WHERE account_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, accountRowMapper, accountId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int saveResetToken(String username, String token, long expiryEpoch) {
        String sql = "UPDATE Account SET reset_token = ?, reset_token_expiry = ? WHERE username = ?";
        return jdbcTemplate.update(sql, token, expiryEpoch, username);
    }

    public boolean resetPasswordWithToken(String token, String newPassword) {
        String sql = "UPDATE Account SET password = ?, reset_token = NULL, reset_token_expiry = NULL " +
                     "WHERE reset_token = ? AND reset_token_expiry > ?";
        int rows = jdbcTemplate.update(sql, newPassword, token, System.currentTimeMillis());
        return rows > 0;
    }
     public boolean deleteAccountById(int accountId) {
        // 1. Delete all posts owned by this account first so the foreign key constraint doesn't fail
        jdbcTemplate.update("DELETE FROM Message WHERE posted_by = ?", accountId);

        // 2. Delete the account itself
        int rows = jdbcTemplate.update("DELETE FROM Account WHERE account_id = ?", accountId);
        return rows > 0;
    }

     public Account findByUsernameAndPassword(String username, String password) {
        
        throw new UnsupportedOperationException("Unimplemented method 'findByUsernameAndPassword'");
     }
}