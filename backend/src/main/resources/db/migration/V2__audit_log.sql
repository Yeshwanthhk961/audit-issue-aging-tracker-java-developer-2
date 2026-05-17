-- V2__audit_log.sql

CREATE TABLE audit_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type   VARCHAR(100)  NOT NULL,
    entity_id     BIGINT,
    action        VARCHAR(50)   NOT NULL,
    performed_by  VARCHAR(150),
    details       TEXT,
    ip_address    VARCHAR(50),
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_action ON audit_log(action);
