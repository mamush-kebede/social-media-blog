package com.social.backend.repository;

import com.social.backend.model.Comment;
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
import java.util.Map;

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
        m.setLikeCount(rs.getInt("like_count"));
        m.setCommentCount(rs.getInt("comment_count"));
        return m;
    };

    private final RowMapper<Comment> commentRowMapper = (rs, rowNum) -> {
        Comment c = new Comment();
        c.setComment_id(rs.getInt("comment_id"));
        c.setMessage_id(rs.getInt("message_id"));
        c.setPosted_by(rs.getInt("posted_by"));
        c.setComment_text(rs.getString("comment_text"));
        c.setTime_posted_epoch(rs.getLong("time_posted_epoch"));
        c.setUsername(rs.getString("username"));
        return c;
    };

    private static final String BASE_MESSAGE_SELECT =
            "SELECT m.*, a.username, " +
            "(SELECT COUNT(*) FROM Message_Like ml WHERE ml.message_id = m.message_id) AS like_count, " +
            "(SELECT COUNT(*) FROM Comment c WHERE c.message_id = m.message_id) AS comment_count " +
            "FROM Message m " +
            "JOIN Account a ON m.posted_by = a.account_id ";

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
        String sql = BASE_MESSAGE_SELECT + "ORDER BY m.time_posted_epoch DESC";
        return jdbcTemplate.query(sql, messageRowMapper);
    }

    public Message findById(Integer messageId) {
        String sql = BASE_MESSAGE_SELECT + "WHERE m.message_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, messageRowMapper, messageId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Message> findByPostedBy(Integer accountId) {
        String sql = BASE_MESSAGE_SELECT + "WHERE m.posted_by = ? ORDER BY m.time_posted_epoch DESC";
        return jdbcTemplate.query(sql, messageRowMapper, accountId);
    }
    public List<Message> findFollowingMessages(Integer followerId) {
    String sql = BASE_MESSAGE_SELECT +
                 "WHERE m.posted_by IN (SELECT following_id FROM Follow WHERE follower_id = ?) " +
                 "ORDER BY m.time_posted_epoch DESC";
    return jdbcTemplate.query(sql, messageRowMapper, followerId);
}

 // --- Search & Trending Hashtags ---

    public List<Message> searchMessages(String query) {
        String pattern = "%" + query.trim().toLowerCase() + "%";
        String sql = BASE_MESSAGE_SELECT +
                     "WHERE LOWER(m.message_text) LIKE ? OR LOWER(a.username) LIKE ? " +
                     "ORDER BY m.time_posted_epoch DESC";
        return jdbcTemplate.query(sql, messageRowMapper, pattern, pattern);
    }

    public List<String> findAllMessageTexts() {
        String sql = "SELECT message_text FROM Message";
        return jdbcTemplate.queryForList(sql, String.class);
    }
    public int updateMessageText(Integer messageId, String newText) {
        String sql = "UPDATE Message SET message_text = ? WHERE message_id = ?";
        return jdbcTemplate.update(sql, newText, messageId);
    }

    public int deleteById(Integer messageId) {
        String sql = "DELETE FROM Message WHERE message_id = ?";
        return jdbcTemplate.update(sql, messageId);
    }

    // --- Likes ---

    public Map<String, Object> toggleLike(int messageId, int accountId) {
        Integer existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Message_Like WHERE message_id = ? AND account_id = ?",
                Integer.class, messageId, accountId
        );

        boolean liked;
        if (existing != null && existing > 0) {
            jdbcTemplate.update("DELETE FROM Message_Like WHERE message_id = ? AND account_id = ?", messageId, accountId);
            liked = false;
        } else {
            jdbcTemplate.update("INSERT INTO Message_Like (message_id, account_id) VALUES (?, ?)", messageId, accountId);
            liked = true;
        }

        Integer totalLikes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Message_Like WHERE message_id = ?",
                Integer.class, messageId
        );

        return Map.of(
                "liked", liked,
                "likeCount", totalLikes != null ? totalLikes : 0
        );
    }

    public List<Integer> getLikedMessageIdsByAccount(int accountId) {
        String sql = "SELECT message_id FROM Message_Like WHERE account_id = ?";
        return jdbcTemplate.queryForList(sql, Integer.class, accountId);
    }

    // --- Comments ---

    public Comment addComment(Comment comment) {
        String sql = "INSERT INTO Comment (message_id, posted_by, comment_text, time_posted_epoch) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, comment.getMessage_id());
            ps.setInt(2, comment.getPosted_by());
            ps.setString(3, comment.getComment_text());
            ps.setLong(4, comment.getTime_posted_epoch());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            comment.setComment_id(keyHolder.getKey().intValue());
        }
        return comment;
    }

    public List<Comment> findCommentsByMessageId(int messageId) {
        String sql = "SELECT c.*, a.username FROM Comment c " +
                     "JOIN Account a ON c.posted_by = a.account_id " +
                     "WHERE c.message_id = ? " +
                     "ORDER BY c.time_posted_epoch ASC";
        return jdbcTemplate.query(sql, commentRowMapper, messageId);
    }
     // --- Bookmarks ---

    public Map<String, Object> toggleBookmark(int messageId, int accountId) {
        Integer existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Bookmark WHERE message_id = ? AND account_id = ?",
                Integer.class, messageId, accountId
        );

        boolean bookmarked;
        if (existing != null && existing > 0) {
            jdbcTemplate.update("DELETE FROM Bookmark WHERE message_id = ? AND account_id = ?", messageId, accountId);
            bookmarked = false;
        } else {
            jdbcTemplate.update("INSERT INTO Bookmark (message_id, account_id) VALUES (?, ?)", messageId, accountId);
            bookmarked = true;
        }

        return Map.of("bookmarked", bookmarked);
    }

    public List<Integer> getBookmarkedMessageIdsByAccount(int accountId) {
        String sql = "SELECT message_id FROM Bookmark WHERE account_id = ?";
        return jdbcTemplate.queryForList(sql, Integer.class, accountId);
    }

    public List<Message> findBookmarkedMessages(int accountId) {
        String sql = BASE_MESSAGE_SELECT +
                     "JOIN Bookmark b ON m.message_id = b.message_id " +
                     "WHERE b.account_id = ? " +
                     "ORDER BY b.bookmark_id DESC";
        return jdbcTemplate.query(sql, messageRowMapper, accountId);
    }
}