-- =============================================
-- Schema: km_appstore
-- Service: km-appstore (App Store)
-- Migration: V1__init_appstore_schema.sql
-- =============================================

SET search_path TO km_appstore;

-- updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Chart repositories
CREATE TABLE chart_repositories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    url             VARCHAR(500)    NOT NULL,
    repo_type       VARCHAR(10)     NOT NULL DEFAULT 'HELM',
    credential_encrypted TEXT,
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    last_synced_at  TIMESTAMPTZ,
    sync_status     VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_chart_repos_name  UNIQUE (name),
    CONSTRAINT ck_chart_repos_type  CHECK (repo_type IN ('HELM', 'OCI')),
    CONSTRAINT ck_chart_repos_sync  CHECK (sync_status IN ('PENDING', 'SYNCING', 'SYNCED', 'FAILED'))
);

-- App templates (Helm Charts)
CREATE TABLE app_templates (
    id              BIGSERIAL       PRIMARY KEY,
    chart_repo_id   BIGINT          NOT NULL,
    chart_name      VARCHAR(100)    NOT NULL,
    display_name    VARCHAR(200),
    description     TEXT,
    icon_url        VARCHAR(500),
    category        VARCHAR(50),
    home_url        VARCHAR(500),
    source_urls     JSONB           DEFAULT '[]',
    keywords        JSONB           DEFAULT '[]',
    is_featured     BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_app_templates_repos FOREIGN KEY (chart_repo_id) REFERENCES chart_repositories(id) ON DELETE CASCADE,
    CONSTRAINT uq_app_templates_repo_chart UNIQUE (chart_repo_id, chart_name)
);

CREATE INDEX idx_app_templates_category ON app_templates (category);
CREATE INDEX idx_app_templates_keywords ON app_templates USING GIN (keywords);
CREATE INDEX idx_app_templates_name ON app_templates (chart_name);

-- App versions
CREATE TABLE app_versions (
    id              BIGSERIAL       PRIMARY KEY,
    template_id     BIGINT          NOT NULL,
    chart_version   VARCHAR(50)     NOT NULL,
    app_version     VARCHAR(50),
    readme          TEXT,
    values_yaml     TEXT,
    values_schema   JSONB,
    chart_url       VARCHAR(500)    NOT NULL,
    digest          VARCHAR(128),
    is_latest       BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_app_versions_templates FOREIGN KEY (template_id) REFERENCES app_templates(id) ON DELETE CASCADE,
    CONSTRAINT uq_app_versions UNIQUE (template_id, chart_version)
);

CREATE INDEX idx_app_versions_template ON app_versions (template_id, is_latest DESC);

-- App releases (installed apps)
CREATE TABLE app_releases (
    id              BIGSERIAL       PRIMARY KEY,
    release_name    VARCHAR(253)    NOT NULL,
    template_id     BIGINT,
    chart_name      VARCHAR(100)    NOT NULL,
    chart_version   VARCHAR(50)     NOT NULL,
    app_version     VARCHAR(50),
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    workspace_id    BIGINT,
    status          VARCHAR(30)     NOT NULL,
    values_override JSONB           NOT NULL DEFAULT '{}',
    revision        INTEGER         NOT NULL DEFAULT 1,
    notes           TEXT,
    installed_by    BIGINT          NOT NULL,
    installed_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_app_releases_templates FOREIGN KEY (template_id) REFERENCES app_templates(id) ON DELETE SET NULL,
    CONSTRAINT uq_app_releases UNIQUE (cluster_id, namespace, release_name),
    CONSTRAINT ck_app_releases_status CHECK (status IN (
        'DEPLOYED', 'FAILED', 'PENDING_INSTALL', 'PENDING_UPGRADE',
        'PENDING_ROLLBACK', 'UNINSTALLING', 'SUPERSEDED', 'UNINSTALLED'
    ))
);

CREATE INDEX idx_app_releases_cluster ON app_releases (cluster_id, namespace);
CREATE INDEX idx_app_releases_workspace ON app_releases (workspace_id);

-- App categories
CREATE TABLE app_categories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(50)     NOT NULL,
    display_name    VARCHAR(100)    NOT NULL,
    icon            VARCHAR(50),
    description     TEXT,
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT uq_app_categories_name UNIQUE (name)
);

INSERT INTO app_categories (name, display_name, icon, sort_order) VALUES
('database',     'Database',        'database',        1),
('messaging',    'Messaging',       'message-circle',  2),
('monitoring',   'Monitoring',      'activity',        3),
('logging',      'Logging',         'file-text',       4),
('networking',   'Networking',      'globe',           5),
('security',     'Security',        'shield',          6),
('storage',      'Storage',         'hard-drive',      7),
('devtools',     'Dev Tools',       'wrench',          8),
('ai-ml',        'AI/ML',           'brain',           9),
('other',        'Other',           'package',         99);

-- Triggers
CREATE TRIGGER trg_chart_repos_updated_at BEFORE UPDATE ON chart_repositories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_app_templates_updated_at BEFORE UPDATE ON app_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_app_releases_updated_at BEFORE UPDATE ON app_releases
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
