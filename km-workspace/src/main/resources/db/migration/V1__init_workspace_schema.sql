SET search_path TO km_workspace;

CREATE OR REPLACE FUNCTION km_workspace.update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE workspaces (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    display_name    VARCHAR(200),
    description     TEXT,
    owner_id        BIGINT          NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,
    CONSTRAINT uq_workspaces_name   UNIQUE (name),
    CONSTRAINT ck_workspaces_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETING'))
);
CREATE INDEX idx_workspaces_owner ON workspaces (owner_id) WHERE deleted_at IS NULL;

CREATE TABLE workspace_members (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL,
    user_id         BIGINT          NOT NULL,
    role_id         BIGINT          NOT NULL,
    joined_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_workspace_members_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    CONSTRAINT uq_workspace_members UNIQUE (workspace_id, user_id)
);
CREATE INDEX idx_workspace_members_user ON workspace_members (user_id);

CREATE TABLE namespace_bindings (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    is_managed      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_namespace_bindings_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    CONSTRAINT uq_namespace_bindings UNIQUE (cluster_id, namespace)
);
CREATE INDEX idx_namespace_bindings_workspace ON namespace_bindings (workspace_id);
CREATE INDEX idx_namespace_bindings_cluster ON namespace_bindings (cluster_id);

CREATE TABLE workspace_quotas (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL UNIQUE,
    cpu_limit       VARCHAR(20),
    memory_limit    VARCHAR(20),
    pod_limit       INTEGER,
    namespace_limit INTEGER         NOT NULL DEFAULT 5,
    storage_limit   VARCHAR(20),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_workspace_quotas_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE
);

CREATE TRIGGER trg_workspaces_updated_at BEFORE UPDATE ON workspaces
    FOR EACH ROW EXECUTE FUNCTION km_workspace.update_updated_at();
CREATE TRIGGER trg_workspace_quotas_updated_at BEFORE UPDATE ON workspace_quotas
    FOR EACH ROW EXECUTE FUNCTION km_workspace.update_updated_at();
