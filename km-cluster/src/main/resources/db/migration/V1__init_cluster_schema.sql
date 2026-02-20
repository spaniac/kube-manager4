-- =============================================
-- Schema: km_cluster
-- Service: km-cluster (클러스터 관리)
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_cluster;
SET search_path TO km_cluster;

-- ── 공통 함수 ──
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ── 클러스터 ──
CREATE TABLE clusters (
    id                  BIGSERIAL       PRIMARY KEY,
    name                VARCHAR(100)    NOT NULL,
    display_name        VARCHAR(200),
    description         TEXT,
    type                VARCHAR(20)     NOT NULL DEFAULT 'K8S',
    connection_type     VARCHAR(20)     NOT NULL DEFAULT 'DIRECT',
    kubeconfig_encrypted TEXT           NOT NULL,
    api_server_url      VARCHAR(500),
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    version             VARCHAR(50),
    node_count          INTEGER         NOT NULL DEFAULT 0,
    last_heartbeat_at   TIMESTAMPTZ,
    metadata            JSONB           NOT NULL DEFAULT '{}',
    created_by          BIGINT,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ,
    version_num         INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT uq_clusters_name      UNIQUE (name),
    CONSTRAINT ck_clusters_type      CHECK (type IN ('K8S', 'KUBEEDGE')),
    CONSTRAINT ck_clusters_conn_type CHECK (connection_type IN ('DIRECT', 'TUNNEL')),
    CONSTRAINT ck_clusters_status    CHECK (status IN ('PENDING', 'CONNECTED', 'DISCONNECTED', 'DEGRADED'))
);

CREATE INDEX idx_clusters_status ON clusters (status) WHERE deleted_at IS NULL;
CREATE INDEX idx_clusters_type ON clusters (type) WHERE deleted_at IS NULL;

-- ── 클러스터 라벨 ──
CREATE TABLE cluster_labels (
    id              BIGSERIAL       PRIMARY KEY,
    cluster_id      BIGINT          NOT NULL,
    label_key       VARCHAR(100)    NOT NULL,
    label_value     VARCHAR(255)    NOT NULL,

    CONSTRAINT fk_cluster_labels_clusters FOREIGN KEY (cluster_id) REFERENCES clusters(id) ON DELETE CASCADE,
    CONSTRAINT uq_cluster_labels UNIQUE (cluster_id, label_key)
);

CREATE INDEX idx_cluster_labels_key_value ON cluster_labels (label_key, label_value);

-- ── 클러스터 상태 이력 ──
CREATE TABLE cluster_status_log (
    id              BIGSERIAL       PRIMARY KEY,
    cluster_id      BIGINT          NOT NULL,
    previous_status VARCHAR(20),
    new_status      VARCHAR(20)     NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_cluster_status_log_clusters FOREIGN KEY (cluster_id) REFERENCES clusters(id) ON DELETE CASCADE
);

CREATE INDEX idx_cluster_status_log_cluster ON cluster_status_log (cluster_id, created_at DESC);

-- ── 트리거 ──
CREATE TRIGGER trg_clusters_updated_at BEFORE UPDATE ON clusters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
