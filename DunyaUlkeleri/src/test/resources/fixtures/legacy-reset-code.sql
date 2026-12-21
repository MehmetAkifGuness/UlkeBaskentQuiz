ALTER TABLE users ADD COLUMN reset_code varchar(255);
INSERT INTO users (username, reset_code) VALUES ('legacy-user', '654321');
