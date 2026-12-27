CREATE TABLE IF NOT EXISTS Account (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    reset_token VARCHAR(255),
    reset_token_expiry BIGINT
);

CREATE TABLE IF NOT EXISTS Message (
    message_id INT PRIMARY KEY AUTO_INCREMENT,
    posted_by INT NOT NULL,
    message_text VARCHAR(255) NOT NULL,
    time_posted_epoch BIGINT NOT NULL,
    FOREIGN KEY (posted_by) REFERENCES Account(account_id)
);

CREATE TABLE IF NOT EXISTS Message_Like (
    like_id INT PRIMARY KEY AUTO_INCREMENT,
    message_id INT NOT NULL,
    account_id INT NOT NULL,
    UNIQUE (message_id, account_id),
    FOREIGN KEY (message_id) REFERENCES Message(message_id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES Account(account_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Comment (
    comment_id INT PRIMARY KEY AUTO_INCREMENT,
    message_id INT NOT NULL,
    posted_by INT NOT NULL,
    comment_text VARCHAR(255) NOT NULL,
    time_posted_epoch BIGINT NOT NULL,
    FOREIGN KEY (message_id) REFERENCES Message(message_id) ON DELETE CASCADE,
    FOREIGN KEY (posted_by) REFERENCES Account(account_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Follow (
    follow_id INT PRIMARY KEY AUTO_INCREMENT,
    follower_id INT NOT NULL,
    following_id INT NOT NULL,
    UNIQUE (follower_id, following_id),
    FOREIGN KEY (follower_id) REFERENCES Account(account_id) ON DELETE CASCADE,
    FOREIGN KEY (following_id) REFERENCES Account(account_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Bookmark (
    bookmark_id INT PRIMARY KEY AUTO_INCREMENT,
    message_id INT NOT NULL,
    account_id INT NOT NULL,
    UNIQUE (message_id, account_id),
    FOREIGN KEY (message_id) REFERENCES Message(message_id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES Account(account_id) ON DELETE CASCADE
);