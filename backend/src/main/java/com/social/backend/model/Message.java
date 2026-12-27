package com.social.backend.model;

public class Message {
    private Integer message_id;
    private Integer posted_by;
    private String message_text;
    private Long time_posted_epoch;
    private String username;
    private int likeCount;
    private int commentCount;

    public Message() {
    }

    public Message(Integer posted_by, String message_text, Long time_posted_epoch) {
        this.posted_by = posted_by;
        this.message_text = message_text;
        this.time_posted_epoch = time_posted_epoch;
    }

    public Message(Integer message_id, Integer posted_by, String message_text, Long time_posted_epoch) {
        this.message_id = message_id;
        this.posted_by = posted_by;
        this.message_text = message_text;
        this.time_posted_epoch = time_posted_epoch;
    }

    public Integer getMessage_id() {
        return message_id;
    }

    public void setMessage_id(Integer message_id) {
        this.message_id = message_id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getPosted_by() {
        return posted_by;
    }

    public void setPosted_by(Integer posted_by) {
        this.posted_by = posted_by;
    }

    public String getMessage_text() {
        return message_text;
    }

    public void setMessage_text(String message_text) {
        this.message_text = message_text;
    }

    public Long getTime_posted_epoch() {
        return time_posted_epoch;
    }

    public void setTime_posted_epoch(Long time_posted_epoch) {
        this.time_posted_epoch = time_posted_epoch;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }
}