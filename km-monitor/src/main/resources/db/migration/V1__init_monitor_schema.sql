-- =============================================
-- Schema: km_monitor
-- Service: km-monitor (모니터링)
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_monitor;
SET search_path TO km_monitor;

CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 대시보드
CREATE TABLE dashboards (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    description     TEXT,
    cluster_id      BIGINT,
    layout          JSONB           NOT NULL DEFAULT '{}',
    is_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT uq_dashboards_name_cluster UNIQUE (name, cluster_id)
);

CREATE INDEX idx_dashboards_cluster ON dashboards (cluster_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_dashboards_created_by ON dashboards (created_by) WHERE deleted_at IS NULL;

-- 대시보드 패널
CREATE TABLE dashboard_panels (
    id              BIGSERIAL       PRIMARY KEY,
    dashboard_id    BIGINT          NOT NULL,
    panel_key       VARCHAR(50)     NOT NULL,
    title           VARCHAR(200)    NOT NULL,
    panel_type      VARCHAR(30)     NOT NULL,
    promql_query    TEXT            NOT NULL,
    position_x      INTEGER         NOT NULL DEFAULT 0,
    position_y      INTEGER         NOT NULL DEFAULT 0,
    width           INTEGER         NOT NULL DEFAULT 6,
    height          INTEGER         NOT NULL DEFAULT 4,
    options         JSONB           NOT NULL DEFAULT '{}',
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT fk_dashboard_panels_dashboards FOREIGN KEY (dashboard_id) REFERENCES dashboards(id) ON DELETE CASCADE,
    CONSTRAINT uq_dashboard_panels_key UNIQUE (dashboard_id, panel_key),
    CONSTRAINT ck_dashboard_panels_type CHECK (panel_type IN (
        'LINE_CHART', 'AREA_CHART', 'STAT', 'TABLE', 'GAUGE', 'DONUT', 'BAR_CHART', 'HEATMAP'
    ))
);

CREATE INDEX idx_dashboard_panels_dashboard ON dashboard_panels (dashboard_id);

-- 알림 규칙
CREATE TABLE alert_rules (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    description     TEXT,
    cluster_id      BIGINT          NOT NULL,
    promql_expr     TEXT            NOT NULL,
    severity        VARCHAR(20)     NOT NULL,
    duration        VARCHAR(20)     NOT NULL DEFAULT '5m',
    channel_id      BIGINT,
    labels          JSONB           NOT NULL DEFAULT '{}',
    annotations     JSONB           NOT NULL DEFAULT '{}',
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_alert_rules_severity CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO'))
);

CREATE INDEX idx_alert_rules_cluster ON alert_rules (cluster_id) WHERE is_enabled = TRUE;
CREATE INDEX idx_alert_rules_severity ON alert_rules (severity) WHERE is_enabled = TRUE;

-- 알림 발생 이력
CREATE TABLE alert_history (
    id              BIGSERIAL       PRIMARY KEY,
    rule_id         BIGINT,
    rule_name       VARCHAR(100)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    severity        VARCHAR(20)     NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    message         TEXT,
    labels          JSONB           NOT NULL DEFAULT '{}',
    fired_at        TIMESTAMPTZ     NOT NULL,
    resolved_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_alert_history_rules FOREIGN KEY (rule_id) REFERENCES alert_rules(id) ON DELETE SET NULL,
    CONSTRAINT ck_alert_history_status CHECK (status IN ('FIRING', 'RESOLVED'))
);

CREATE INDEX idx_alert_history_cluster ON alert_history (cluster_id, created_at DESC);
CREATE INDEX idx_alert_history_status ON alert_history (status, fired_at DESC);

-- 프리셋 메트릭 쿼리
CREATE TABLE metric_presets (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    category        VARCHAR(50)     NOT NULL,
    display_name    VARCHAR(200)    NOT NULL,
    promql_query    TEXT            NOT NULL,
    unit            VARCHAR(30),
    description     TEXT,
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT uq_metric_presets_name UNIQUE (name)
);

-- 기본 프리셋 데이터
INSERT INTO metric_presets (name, category, display_name, promql_query, unit, sort_order) VALUES
('cluster_cpu_usage', 'cluster', 'CPU 사용률',
 'sum(rate(container_cpu_usage_seconds_total{container!=""}[5m])) / sum(machine_cpu_cores) * 100',
 'percent', 1),
('cluster_memory_usage', 'cluster', '메모리 사용률',
 'sum(container_memory_working_set_bytes{container!=""}) / sum(machine_memory_bytes) * 100',
 'percent', 2),
('cluster_pod_count', 'cluster', 'Pod 수',
 'count(kube_pod_info)', 'count', 3),
('cluster_node_count', 'cluster', '노드 수',
 'count(kube_node_info)', 'count', 4),
('node_cpu_usage', 'node', '노드 CPU 사용률',
 'sum(rate(node_cpu_seconds_total{mode!="idle"}[5m])) by (instance) * 100',
 'percent', 1),
('node_memory_usage', 'node', '노드 메모리 사용률',
 '(1 - node_memory_MemAvailable_bytes / node_memory_MemTotal_bytes) * 100',
 'percent', 2),
('pod_cpu_usage', 'pod', 'Pod CPU 사용률',
 'sum(rate(container_cpu_usage_seconds_total{container!="",pod=~"$pod"}[5m])) by (pod)',
 'cores', 1),
('pod_memory_usage', 'pod', 'Pod 메모리 사용량',
 'sum(container_memory_working_set_bytes{container!="",pod=~"$pod"}) by (pod)',
 'bytes', 2);

-- 트리거
CREATE TRIGGER trg_dashboards_updated_at BEFORE UPDATE ON dashboards
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_alert_rules_updated_at BEFORE UPDATE ON alert_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
