CREATE TABLE duel_sessions (
    session_id varchar(64) PRIMARY KEY,
    room_code varchar(32) UNIQUE,
    status varchar(20) NOT NULL,
    metadata text NOT NULL,
    version bigint NOT NULL,
    archived boolean NOT NULL DEFAULT false,
    result_applied boolean NOT NULL DEFAULT false,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE duel_players (
    session_id varchar(64) NOT NULL REFERENCES duel_sessions(session_id) ON DELETE CASCADE,
    player_id varchar(64) NOT NULL,
    user_id bigint REFERENCES users(id) ON DELETE SET NULL,
    username varchar(255),
    score integer NOT NULL,
    player_order integer NOT NULL,
    active boolean NOT NULL DEFAULT true,
    entered_match boolean NOT NULL DEFAULT false,
    role_code varchar(20) NOT NULL DEFAULT 'PARTICIPANT' CHECK (role_code IN ('HOST','PARTICIPANT')),
    PRIMARY KEY (session_id, player_id)
);
CREATE INDEX idx_duel_players_user ON duel_players(user_id);
CREATE TABLE duel_rounds (
    session_id varchar(64) NOT NULL REFERENCES duel_sessions(session_id) ON DELETE CASCADE,
    round_number integer NOT NULL CHECK (round_number > 0),
    metadata text NOT NULL,
    PRIMARY KEY (session_id, round_number)
);
CREATE TABLE duel_round_options (
    session_id varchar(64) NOT NULL,
    round_number integer NOT NULL,
    option_index integer NOT NULL CHECK (option_index >= 0),
    option_text varchar(1024) NOT NULL,
    PRIMARY KEY (session_id, round_number, option_index),
    FOREIGN KEY (session_id, round_number) REFERENCES duel_rounds(session_id, round_number) ON DELETE CASCADE
);
CREATE TABLE duel_answers (
    session_id varchar(64) NOT NULL,
    round_number integer NOT NULL,
    player_id varchar(64) NOT NULL,
    selected_option varchar(1024) NOT NULL,
    time_taken_ms bigint NOT NULL CHECK (time_taken_ms >= 0),
    earned_score integer NOT NULL,
    PRIMARY KEY (session_id, round_number, player_id),
    FOREIGN KEY (session_id, round_number) REFERENCES duel_rounds(session_id, round_number) ON DELETE CASCADE,
    FOREIGN KEY (session_id, player_id) REFERENCES duel_players(session_id, player_id) ON DELETE CASCADE
);
CREATE TABLE conquest_sessions (
    session_id varchar(64) PRIMARY KEY,
    room_code varchar(32) UNIQUE,
    status varchar(20) NOT NULL,
    metadata text NOT NULL,
    version bigint NOT NULL,
    archived boolean NOT NULL DEFAULT false,
    result_applied boolean NOT NULL DEFAULT false,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE conquest_players (
    session_id varchar(64) NOT NULL REFERENCES conquest_sessions(session_id) ON DELETE CASCADE,
    player_id varchar(64) NOT NULL,
    user_id bigint REFERENCES users(id) ON DELETE SET NULL,
    username varchar(255),
    color_hex varchar(32),
    player_type varchar(20) NOT NULL,
    score integer NOT NULL,
    conquered_count integer NOT NULL,
    remaining_lives integer NOT NULL,
    ready boolean NOT NULL,
    player_order integer NOT NULL,
    active boolean NOT NULL DEFAULT true,
    entered_match boolean NOT NULL DEFAULT false,
    role_code varchar(20) NOT NULL DEFAULT 'PARTICIPANT' CHECK (role_code IN ('HOST','PARTICIPANT')),
    PRIMARY KEY (session_id, player_id)
);
CREATE INDEX idx_conquest_players_user ON conquest_players(user_id);
CREATE TABLE conquest_rounds (
    session_id varchar(64) NOT NULL REFERENCES conquest_sessions(session_id) ON DELETE CASCADE,
    round_number integer NOT NULL CHECK (round_number > 0),
    metadata text NOT NULL,
    PRIMARY KEY (session_id, round_number)
);
CREATE TABLE conquest_country_claims (
    session_id varchar(64) NOT NULL,
    iso_code varchar(8) NOT NULL,
    player_id varchar(64) NOT NULL,
    color_hex varchar(32),
    PRIMARY KEY (session_id, iso_code),
    FOREIGN KEY (session_id) REFERENCES conquest_sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (session_id, player_id) REFERENCES conquest_players(session_id, player_id) ON DELETE CASCADE
);
