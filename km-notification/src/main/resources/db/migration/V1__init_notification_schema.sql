-- =============================================
-- Schema: km_notification
-- Service: km-notification (알림)
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_notification;
SET search_path TO km_notification;

CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 알림 채널
CREATE TABLE notification_channels (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    channel_type    VARCHAR(20)     NOT NULL,
    config_encrypted TEXT           NOT NULL,
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    is_verified     BOOLEAN         NOT NULL DEFAULT FALSE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_notification_channels_name UNIQUE (name),
    CONSTRAINT ck_notification_channel_type CHECK (channel_type IN ('EMAIL', 'SLACK', 'WEBHOOK', 'TELEGRAM'))
);

-- 알림 구독
CREATE TABLE notification_subscriptions (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    event_pattern   VARCHAR(255)    NOT NULL,
    channel_id      BIGINT          NOT NULL,
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_subscriptions_channels FOREIGN KEY (channel_id) REFERENCES notification_channels(id) ON DELETE CASCADE,
    CONSTRAINT uq_subscriptions UNIQUE (user_id, event_pattern, channel_id)
);

CREATE INDEX idx_subscriptions_user ON notification_subscriptions (user_id) WHERE is_enabled = TRUE;
CREATE INDEX idx_subscriptions_event ON notification_subscriptions (event_pattern) WHERE is_enabled = TRUE;

-- 알림 발송 이력 (파티션)
CREATE TABLE notification_history (
    id              BIGSERIAL,
    channel_id      BIGINT,
    channel_name    VARCHAR(100)    NOT NULL,
    channel_type    VARCHAR(20)     NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    event_source    VARCHAR(50)     NOT NULL,
    severity        VARCHAR(20),
    title           VARCHAR(500)    NOT NULL,
    message         TEXT            NOT NULL,
    metadata        JSONB           NOT NULL DEFAULT '{}',
    status          VARCHAR(20)     NOT NULL,
    error_message   TEXT,
    retry_count     INTEGER         NOT NULL DEFAULT 0,
    sent_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_notification_history_status CHECK (status IN ('PENDING', 'SENT', 'FAILED', 'RETRYING'))
) PARTITION BY RANGE (created_at);

CREATE TABLE notification_history_2026_01 PARTITION OF notification_history
    FOR VALUES FROM ('2026-01-01') TO ('2026-02-01');
CREATE TABLE notification_history_2026_02 PARTITION OF notification_history
    FOR VALUES FROM ('2026-02-01') TO ('2026-03-01');
CREATE TABLE notification_history_2026_03 PARTITION OF notification_history
    FOR VALUES FROM ('2026-03-01') TO ('2026-04-01');

CREATE INDEX idx_notification_history_channel ON notification_history (channel_id, created_at DESC);
CREATE INDEX idx_notification_history_event ON notification_history (event_type, created_at DESC);
CREATE INDEX idx_notification_history_status ON notification_history (status) WHERE status IN ('PENDING', 'RETRYING');

-- 인앱 알림
CREATE TABLE in_app_notifications (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    title           VARCHAR(500)    NOT NULL,
    message         TEXT            NOT NULL,
    severity        VARCHAR(20)     NOT NULL DEFAULT 'INFO',
    event_type      VARCHAR(100),
    link            VARCHAR(500),
    is_read         BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_in_app_severity CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO'))
);

CREATE INDEX idx_in_app_notifications_user ON in_app_notifications (user_id, is_read, created_at DESC);

-- 알림 무음 설정
CREATE TABLE notification_silences (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    event_pattern   VARCHAR(255)    NOT NULL,
    reason          TEXT,
    starts_at       TIMESTAMPTZ     NOT NULL,
    ends_at         TIMESTAMPTZ     NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_silence_time CHECK (ends_at > starts_at)
);

CREATE INDEX idx_notification_silences_user ON notification_silences (user_id, starts_at, ends_at);

-- 알림 템플릿
CREATE TABLE notification_templates (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    channel_type    VARCHAR(20)     NOT NULL,
    title_template  VARCHAR(500)    NOT NULL,
    body_template   TEXT            NOT NULL,
    is_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_notification_templates UNIQUE (name),
    CONSTRAINT ck_templates_channel_type CHECK (channel_type IN ('EMAIL', 'SLACK', 'WEBHOOK', 'TELEGRAM'))
);

-- 기본 템플릿
INSERT INTO notification_templates (name, event_type, channel_type, title_template, body_template, is_default) VALUES
('cluster_disconnected_slack', 'ClusterStatusChanged', 'SLACK',
 '{{.Severity}} 클러스터 연결 끊김',
 '클러스터 *{{.ClusterName}}*의 연결이 끊겼습니다.\n원인: {{.Reason}}\n시각: {{.Timestamp}}',
 TRUE),
('alert_fired_slack', 'AlertFired', 'SLACK',
 '{{.Severity}} {{.AlertName}}',
 '알림: *{{.AlertName}}*\n클러스터: {{.ClusterName}}\n심각도: {{.Severity}}\n메시지: {{.Message}}',
 TRUE),
('pipeline_failed_slack', 'PipelineRunCompleted', 'SLACK',
 '파이프라인 실패: {{.PipelineName}}',
 '파이프라인 *{{.PipelineName}}*의 실행이 실패했습니다.\n실행: {{.RunName}}\n소요시간: {{.Duration}}',
 TRUE);

-- 트리거
CREATE TRIGGER trg_notification_channels_updated_at BEFORE UPDATE ON notification_channels
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_notification_subscriptions_updated_at BEFORE UPDATE ON notification_subscriptions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_notification_templates_updated_at BEFORE UPDATE ON notification_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
