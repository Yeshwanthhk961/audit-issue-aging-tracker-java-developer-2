-- V1__init.sql
-- Core audit_issue table

CREATE TABLE audit_issue (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(255)    NOT NULL,
    description     TEXT,
    department      VARCHAR(100)    NOT NULL,
    assigned_to     VARCHAR(150),
    status          VARCHAR(50)     NOT NULL DEFAULT 'Open',
    severity        VARCHAR(50)     NOT NULL DEFAULT 'Medium',
    category        VARCHAR(100),
    due_date        DATE,
    raised_date     DATE            NOT NULL DEFAULT (CURRENT_DATE),
    closed_date     DATE,
    ai_description  TEXT,
    is_fallback     BOOLEAN         DEFAULT FALSE,
    file_url        VARCHAR(500),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE
);

-- Indexes for common queries
CREATE INDEX idx_audit_issue_status      ON audit_issue(status);
CREATE INDEX idx_audit_issue_department  ON audit_issue(department);
CREATE INDEX idx_audit_issue_severity    ON audit_issue(severity);
CREATE INDEX idx_audit_issue_due_date    ON audit_issue(due_date);
CREATE INDEX idx_audit_issue_raised_date ON audit_issue(raised_date);
CREATE INDEX idx_audit_issue_deleted     ON audit_issue(deleted);

-- Users table for JWT auth
CREATE TABLE app_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(100)    NOT NULL UNIQUE,
    email       VARCHAR(255)    NOT NULL UNIQUE,
    password    VARCHAR(255)    NOT NULL,
    role        VARCHAR(50)     NOT NULL DEFAULT 'ROLE_USER',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_username ON app_user(username);
CREATE INDEX idx_user_email    ON app_user(email);
