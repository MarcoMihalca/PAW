-- ============================================================
-- V4: Crearea tabelei pentru inscrierile / contributiile
--     ciclistilor la o provocare activa (km parcursi)
-- ============================================================

CREATE TABLE challenge_entries (
    id              BIGSERIAL PRIMARY KEY,
    challenge_id    BIGINT        NOT NULL,
    user_id         BIGINT        NOT NULL,
    logged_km       NUMERIC(8, 2) NOT NULL,
    avg_speed_kmh   NUMERIC(5, 2),
    comment         VARCHAR(300),
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_entries_challenge
        FOREIGN KEY (challenge_id) REFERENCES cycling_challenges(id) ON DELETE CASCADE,
    CONSTRAINT fk_entries_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_entries_challenge_id ON challenge_entries(challenge_id);
CREATE INDEX idx_entries_user_id ON challenge_entries(user_id);
