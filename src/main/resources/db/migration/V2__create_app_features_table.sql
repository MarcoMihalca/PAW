-- ============================================================
-- V2: Crearea tabelei pentru functionalitatile aplicatiei mobile
--     (Sectiunea de prezentare a aplicatiei de ciclism)
-- ============================================================

CREATE TABLE app_features (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(120) NOT NULL,
    category        VARCHAR(40)  NOT NULL,
    description     TEXT         NOT NULL,
    icon_name       VARCHAR(60),
    app_version     VARCHAR(25)  NOT NULL,
    is_highlighted  BOOLEAN      NOT NULL DEFAULT FALSE,
    display_order   INTEGER      NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_app_features_category ON app_features(category);
