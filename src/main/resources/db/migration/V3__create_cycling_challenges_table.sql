-- ============================================================
-- V3: Crearea tabelei pentru provocarile / traseele de ciclism
--     Include timer-ul de expirare (expires_at) si kilometrii
--     colectati in timp real de comunitate (current_total_km)
-- ============================================================

CREATE TABLE cycling_challenges (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(150)   NOT NULL,
    description         TEXT           NOT NULL,
    location            VARCHAR(100)   NOT NULL,
    difficulty          VARCHAR(20)    NOT NULL,
    route_distance_km   NUMERIC(8, 2)  NOT NULL,
    elevation_gain_m    INTEGER        NOT NULL DEFAULT 0,
    target_total_km     NUMERIC(10, 2) NOT NULL,
    current_total_km    NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    participants_count  INTEGER        NOT NULL DEFAULT 0,
    expires_at          TIMESTAMP      NOT NULL,
    status              VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    created_by          BIGINT         NOT NULL,
    created_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_challenges_created_by
        FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE INDEX idx_challenges_status ON cycling_challenges(status);
CREATE INDEX idx_challenges_difficulty ON cycling_challenges(difficulty);
CREATE INDEX idx_challenges_location ON cycling_challenges(location);
