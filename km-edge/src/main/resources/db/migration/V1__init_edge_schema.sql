-- =============================================
-- Schema: km_edge
-- Service: km-edge (Edge Management)
-- Migration: V1__init_edge_schema.sql
-- =============================================

SET search_path TO km_edge;

-- updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Edge node metadata
CREATE TABLE edge_node_metadata (
    id              BIGSERIAL       PRIMARY KEY,
    node_name       VARCHAR(253)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    region          VARCHAR(100),
    location        VARCHAR(255),
    description     TEXT,
    tags            JSONB           NOT NULL DEFAULT '[]',
    onboarding_token_hash VARCHAR(255),
    onboarding_token_expires_at TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_edge_node_meta UNIQUE (cluster_id, node_name)
);

CREATE INDEX idx_edge_node_meta_cluster ON edge_node_metadata (cluster_id);

-- Device model metadata
CREATE TABLE device_model_metadata (
    id              BIGSERIAL       PRIMARY KEY,
    model_name      VARCHAR(253)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    display_name    VARCHAR(200),
    description     TEXT,
    protocol        VARCHAR(30),
    property_count  INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_device_model_meta UNIQUE (cluster_id, namespace, model_name)
);

-- Device metadata
CREATE TABLE device_metadata (
    id              BIGSERIAL       PRIMARY KEY,
    device_name     VARCHAR(253)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    model_id        BIGINT,
    edge_node_name  VARCHAR(253),
    display_name    VARCHAR(200),
    description     TEXT,
    location        VARCHAR(255),
    tags            JSONB           NOT NULL DEFAULT '[]',
    last_status     VARCHAR(20)     NOT NULL DEFAULT 'UNKNOWN',
    last_status_at  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_device_meta_model FOREIGN KEY (model_id) REFERENCES device_model_metadata(id) ON DELETE SET NULL,
    CONSTRAINT uq_device_meta UNIQUE (cluster_id, namespace, device_name),
    CONSTRAINT ck_device_status CHECK (last_status IN ('ONLINE', 'OFFLINE', 'UNKNOWN'))
);

CREATE INDEX idx_device_meta_cluster ON device_metadata (cluster_id, namespace);
CREATE INDEX idx_device_meta_node ON device_metadata (edge_node_name);
CREATE INDEX idx_device_meta_status ON device_metadata (last_status);

-- Triggers
CREATE TRIGGER trg_edge_node_meta_updated_at BEFORE UPDATE ON edge_node_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_device_model_meta_updated_at BEFORE UPDATE ON device_model_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_device_meta_updated_at BEFORE UPDATE ON device_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
