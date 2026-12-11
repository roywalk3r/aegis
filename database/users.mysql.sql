CREATE TABLE IF NOT EXISTS users (
    id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username varchar(255) COLLATE utf8mb4_0900_bin NOT NULL UNIQUE,
    first_name text NOT NULL,
    last_name text NOT NULL,
    password_hash text NOT NULL,
    created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
