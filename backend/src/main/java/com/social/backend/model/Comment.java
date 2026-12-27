package com.social.backend.model;

public class Comment {
    private Integer comment_id;
    private Integer message_id;
    private Integer posted_by;
    private String comment_text;
    private Long time_posted_epoch;
    private String username;

    public Comment() {
    }

    public Integer getComment_id() {
        return comment_id;
    }

    public void setComment_id(Integer comment_id) {
        this.comment_id = comment_id;
    }

    public Integer getMessage_id() {
        return message_id;
    }

    public void setMessage_id(Integer message_id) {
        this.message_id = message_id;
    }

    public Integer getPosted_by() {
        return posted_by;
    }

    public void setPosted_by(Integer posted_by) {
        this.posted_by = posted_by;
    }

    public String getComment_text() {
        return comment_text;
    }

    public void setComment_text(String comment_text) {
        this.comment_text = comment_text;
    }

    public Long getTime_posted_epoch() {
        return time_posted_epoch;
    }

    public void setTime_posted_epoch(Long time_posted_epoch) {
        this.time_posted_epoch = time_posted_epoch;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}