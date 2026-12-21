-- Existing reset codes lack an independent issue time and must be reissued.
-- Accounts, passwords and verification-code state remain unchanged.
ALTER TABLE users ADD COLUMN IF NOT EXISTS reset_code_generation_time timestamp;
ALTER TABLE users ADD COLUMN IF NOT EXISTS reset_failed_attempt_count integer NOT NULL DEFAULT 0;
