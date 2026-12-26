package com.social.backend.repository;

import com.social.backend.model.Message;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class MessageRepository {

    private final JdbcTemplate jdbcTemplate;

    public MessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Message> messageRowMapper = (rs, rowNum) -> {
        Message m = new Message();
        m.setMessage_id(rs.getInt("message_id"));
        m.setPosted_by(rs.getInt("posted_by"));
        m.setMessage_text(rs.getString("message_text"));
        m.setTime_posted_epoch(rs.getLong("time_posted_epoch"));
        m.setUsername(rs.getString("username"));
        return m;
    };

    public Message save(Message message) {
        String sql = "INSERT INTO Message (posted_by, message_text, time_posted_epoch) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, message.getPosted_by());
            ps.setString(2, message.getMessage_text());
            ps.setLong(3, message.getTime_posted_epoch());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            message.setMessage_id(keyHolder.getKey().intValue());
        }
        return message;
    }

    public List<Message> findAll() {
        String sql = "SELECT m.*, a.username FROM Message m " +
                     "JOIN Account a ON m.posted_by = a.account_id " +
                     "ORDER BY m.time_posted_epoch DESC";
        return jdbcTemplate.query(sql, messageRowMapper);
    }

    public Message findById(Integer messageId) {
        String sql = "SELECT m.*, a.username FROM Message m " +
                     "JOIN Account a ON m.posted_by = a.account_id " +
                     "WHERE m.message_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, messageRowMapper, messageId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Message> findByPostedBy(Integer accountId) {
        String sql = "SELECT m.*, a.username FROM Message m " +
                     "JOIN Account a ON m.posted_by = a.account_id " +
                     "WHERE m.posted_by = ? " +
                     "ORDER BY m.time_posted_epoch DESC";
        return jdbcTemplate.query(sql, messageRowMapper, accountId);
    }

    public int updateMessageText(Integer messageId, String newText) {
        String sql = "UPDATE Message SET message_text = ? WHERE message_id = ?";
        return jdbcTemplate.update(sql, newText, messageId);
    }

    public int deleteById(Integer messageId) {
        String sql = "DELETE FROM Message WHERE message_id = ?";
        return jdbcTemplate.update(sql, messageId);
    }
}