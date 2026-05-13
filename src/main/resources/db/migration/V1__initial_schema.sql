CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       display_name VARCHAR(100),
                       avatar_url VARCHAR(255),
                       created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                       last_seen TIMESTAMP
);

CREATE TABLE rooms (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL UNIQUE,
                       description VARCHAR(255),
                       created_by BIGINT NOT NULL REFERENCES users(id),
                       created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE room_members (
                              room_id BIGINT NOT NULL REFERENCES rooms(id),
                              user_id BIGINT NOT NULL REFERENCES users(id),
                              joined_at TIMESTAMP NOT NULL DEFAULT NOW(),
                              PRIMARY KEY (room_id, user_id)
);

CREATE TABLE messages (
                          id BIGSERIAL PRIMARY KEY,
                          room_id BIGINT NOT NULL REFERENCES rooms(id),
                          sender_id BIGINT NOT NULL REFERENCES users(id),
                          content TEXT NOT NULL,
                          message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
                          sent_at TIMESTAMP NOT NULL DEFAULT NOW(),
                          edited_at TIMESTAMP,
                          is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_messages_room_id ON messages(room_id);
CREATE INDEX idx_messages_sent_at ON messages(sent_at);
CREATE INDEX idx_room_members_user_id ON room_members(user_id);