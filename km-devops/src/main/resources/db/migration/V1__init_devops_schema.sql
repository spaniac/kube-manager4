-- =============================================
-- Schema: km_devops
-- Service: km-devops (CI/CD)
-- Migration: V1__init_devops_schema.sql
-- =============================================

SET search_path TO km_devops;

-- updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Git credentials
CREATE TABLE git_credentials (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    workspace_id    BIGINT          NOT NULL,
    credential_type VARCHAR(20)     NOT NULL,
    data_encrypted  TEXT            NOT NULL,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_git_credentials_name_workspace UNIQUE (name, workspace_id),
    CONSTRAINT ck_git_credentials_type CHECK (credential_type IN ('BASIC', 'SSH_KEY', 'TOKEN'))
);

-- Git repositories
CREATE TABLE git_repositories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    url             VARCHAR(500)    NOT NULL,
    provider        VARCHAR(20)     NOT NULL,
    default_branch  VARCHAR(100)    NOT NULL DEFAULT 'main',
    credential_id   BIGINT,
    workspace_id    BIGINT          NOT NULL,
    webhook_secret_encrypted TEXT,
    last_synced_at  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_git_repos_credentials FOREIGN KEY (credential_id) REFERENCES git_credentials(id) ON DELETE SET NULL,
    CONSTRAINT uq_git_repos_name_workspace UNIQUE (name, workspace_id),
    CONSTRAINT ck_git_repos_provider CHECK (provider IN ('GITHUB', 'GITLAB', 'BITBUCKET', 'GENERIC'))
);

CREATE INDEX idx_git_repos_workspace ON git_repositories (workspace_id);

-- Pipelines
CREATE TABLE pipelines (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    description     TEXT,
    workspace_id    BIGINT          NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    pipeline_type   VARCHAR(20)     NOT NULL DEFAULT 'TEKTON',
    git_repo_id     BIGINT,
    git_branch      VARCHAR(100)    NOT NULL DEFAULT 'main',
    pipeline_file_path VARCHAR(500),
    trigger_type    VARCHAR(20)     NOT NULL DEFAULT 'MANUAL',
    last_run_status VARCHAR(20),
    last_run_at     TIMESTAMPTZ,
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT fk_pipelines_git_repos FOREIGN KEY (git_repo_id) REFERENCES git_repositories(id) ON DELETE SET NULL,
    CONSTRAINT uq_pipelines_name_workspace UNIQUE (name, workspace_id),
    CONSTRAINT ck_pipelines_type CHECK (pipeline_type IN ('TEKTON', 'ARGOCD')),
    CONSTRAINT ck_pipelines_trigger CHECK (trigger_type IN ('MANUAL', 'WEBHOOK', 'SCHEDULE')),
    CONSTRAINT ck_pipelines_status CHECK (last_run_status IS NULL OR
        last_run_status IN ('RUNNING', 'SUCCEEDED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX idx_pipelines_workspace ON pipelines (workspace_id) WHERE deleted_at IS NULL;

-- Pipeline runs
CREATE TABLE pipeline_runs (
    id              BIGSERIAL       PRIMARY KEY,
    pipeline_id     BIGINT          NOT NULL,
    run_name        VARCHAR(255)    NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'RUNNING',
    trigger_type    VARCHAR(20)     NOT NULL,
    trigger_info    JSONB           NOT NULL DEFAULT '{}',
    params          JSONB           NOT NULL DEFAULT '{}',
    started_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    completed_at    TIMESTAMPTZ,
    duration_seconds INTEGER,
    created_by      BIGINT,

    CONSTRAINT fk_pipeline_runs_pipelines FOREIGN KEY (pipeline_id) REFERENCES pipelines(id) ON DELETE CASCADE,
    CONSTRAINT ck_pipeline_runs_status CHECK (status IN ('PENDING', 'RUNNING', 'SUCCEEDED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX idx_pipeline_runs_pipeline ON pipeline_runs (pipeline_id, started_at DESC);
CREATE INDEX idx_pipeline_runs_status ON pipeline_runs (status);

-- Argo CD applications
CREATE TABLE argocd_applications (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    workspace_id    BIGINT          NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    argocd_name     VARCHAR(255)    NOT NULL,
    git_repo_url    VARCHAR(500),
    git_path        VARCHAR(500),
    sync_status     VARCHAR(20),
    health_status   VARCHAR(20),
    last_synced_at  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_argocd_apps_workspace ON argocd_applications (workspace_id);

-- Triggers
CREATE TRIGGER trg_git_credentials_updated_at BEFORE UPDATE ON git_credentials
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_git_repos_updated_at BEFORE UPDATE ON git_repositories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_pipelines_updated_at BEFORE UPDATE ON pipelines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_argocd_apps_updated_at BEFORE UPDATE ON argocd_applications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
