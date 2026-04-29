CREATE DATABASE IF NOT EXISTS zerovault;
USE zerovault;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    storage_name VARCHAR(255) NOT NULL UNIQUE,
    content_type VARCHAR(255),
    file_size BIGINT NOT NULL,
    salt VARBINARY(255) NOT NULL,
    iv VARBINARY(255) NOT NULL,
    uploaded_at DATETIME NOT NULL,
    CONSTRAINT fk_files_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS keyword_index (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    keyword_hash VARCHAR(255) NOT NULL,
    frequency INT NOT NULL,
    CONSTRAINT fk_keyword_file
        FOREIGN KEY (file_id) REFERENCES files(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_keyword_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_files_user_id ON files(user_id);
CREATE INDEX idx_keyword_user_hash ON keyword_index(user_id, keyword_hash);
CREATE INDEX idx_keyword_file_id ON keyword_index(file_id);
