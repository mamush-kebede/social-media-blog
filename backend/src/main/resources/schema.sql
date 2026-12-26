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