-- =============================================
-- Schema: km_logging
-- Service: km-logging (로깅/감사)
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_logging;
SET search_path TO km_logging;

-- 감사 로그 (파티션 테이블)
CREATE TABLE audit_logs (
    id              BIGSERIAL,
    user_id         BIGINT,
    username        VARCHAR(50),
    cluster_id      BIGINT,
    cluster_name    VARCHAR(100),
    action          VARCHAR(20)     NOT NULL,
    resource_type   VARCHAR(50),
    resource_name   VARCHAR(255),
    namespace       VARCHAR(253),
    request_body    JSONB,
    response_code   INTEGER,
    ip_address      INET,
    user_agent      VARCHAR(500),
    trace_id        VARCHAR(64),
    duration_ms     INTEGER,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_audit_logs_action CHECK (action IN (
        'CREATE', 'UPDATE', 'DELETE', 'EXEC', 'APPLY',
        'LOGIN', 'LOGOUT', 'LOGIN_FAILED',
        'REGISTER', 'DEREGISTER', 'SCALE', 'ROLLBACK'
    ))
) PARTITION BY RANGE (created_at);

-- 월별 파티션 생성 (초기 3개월)
CREATE TABLE audit_logs_2026_01 PARTITION OF audit_logs
    FOR VALUES FROM ('2026-01-01') TO ('2026-02-01');
CREATE TABLE audit_logs_2026_02 PARTITION OF audit_logs
    FOR VALUES FROM ('2026-02-01') TO ('2026-03-01');
CREATE TABLE audit_logs_2026_03 PARTITION OF audit_logs
    FOR VALUES FROM ('2026-03-01') TO ('2026-04-01');

-- 인덱스
CREATE INDEX idx_audit_logs_user_created ON audit_logs (user_id, created_at DESC);
CREATE INDEX idx_audit_logs_cluster_created ON audit_logs (cluster_id, created_at DESC);
CREATE INDEX idx_audit_logs_action ON audit_logs (action, created_at DESC);
CREATE INDEX idx_audit_logs_resource ON audit_logs (resource_type, resource_name, created_at DESC);
CREATE INDEX idx_audit_logs_trace ON audit_logs (trace_id);
