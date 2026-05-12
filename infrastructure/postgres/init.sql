CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id           VARCHAR(36) PRIMARY KEY,
    email        VARCHAR(255) UNIQUE NOT NULL,
    password     TEXT NOT NULL,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NOT NULL,
    role         VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE transactions (
    id                   VARCHAR(36) PRIMARY KEY,
    user_id              VARCHAR(36) NOT NULL REFERENCES users(id),
    card_number          TEXT NOT NULL,
    masked_card_number   VARCHAR(25) NOT NULL,
    amount               NUMERIC(18,2) NOT NULL,
    currency             CHAR(3) NOT NULL DEFAULT 'USD',
    merchant_id          VARCHAR(100) NOT NULL,
    merchant_category    VARCHAR(50),
    location_lat         DECIMAL(9,6),
    location_lon         DECIMAL(9,6),
    location_city        VARCHAR(100),
    location_country     CHAR(2),
    ip_address           VARCHAR(45),
    device_fingerprint   VARCHAR(255),
    status               VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    risk_score           DECIMAL(5,4),
    is_fraudulent        BOOLEAN NOT NULL DEFAULT FALSE,
    timestamp            TIMESTAMPTZ NOT NULL,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_user_id   ON transactions(user_id);
CREATE INDEX idx_transactions_timestamp ON transactions(timestamp DESC);
CREATE INDEX idx_transactions_status    ON transactions(status);
CREATE INDEX idx_transactions_card_ts   ON transactions(masked_card_number, timestamp DESC);

CREATE TABLE fraud_alerts (
    id               VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    transaction_id   VARCHAR(36) NOT NULL REFERENCES transactions(id),
    rule_violations  JSONB NOT NULL DEFAULT '[]',
    rule_score       DECIMAL(5,4) NOT NULL,
    ml_score         DECIMAL(5,4),
    final_risk_score DECIMAL(5,4) NOT NULL,
    is_fraudulent    BOOLEAN NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    resolved_at      TIMESTAMPTZ,
    resolved_by      VARCHAR(36) REFERENCES users(id),
    notes            TEXT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_alerts_status     ON fraud_alerts(status);
CREATE INDEX idx_alerts_created_at ON fraud_alerts(created_at DESC);

CREATE TABLE fraud_rules (
    id          VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    name        VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    rule_type   VARCHAR(50) NOT NULL,
    parameters  JSONB NOT NULL,
    weight      DECIMAL(4,2) NOT NULL DEFAULT 1.0,
    severity    VARCHAR(20) NOT NULL,
    is_enabled  BOOLEAN NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(36) REFERENCES users(id),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_logs (
    id          BIGSERIAL PRIMARY KEY,
    user_id     VARCHAR(36) REFERENCES users(id),
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   VARCHAR(100),
    old_value   JSONB,
    new_value   JSONB,
    ip_address  VARCHAR(45),
    user_agent  TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO fraud_rules (name, description, rule_type, parameters, weight, severity) VALUES
  ('HIGH_AMOUNT','Flag transactions above threshold','AMOUNT_CHECK','{"threshold":5000}',0.8,'HIGH'),
  ('RAPID_TRANSACTIONS','Multiple transactions in short window','VELOCITY_CHECK','{"max_count":5,"window_minutes":1}',0.9,'HIGH'),
  ('IMPOSSIBLE_TRAVEL','Physically impossible location change','GEOLOCATION_CHECK','{"max_speed_kmh":900}',1.0,'CRITICAL'),
  ('BLACKLISTED_CARD','Card on fraud blacklist','BLACKLIST_CHECK','{}',1.0,'CRITICAL'),
  ('LATE_NIGHT_INTL','International transaction late night','TIME_GEO_CHECK','{"hours":[0,1,2,3,4,5]}',0.6,'MEDIUM');
