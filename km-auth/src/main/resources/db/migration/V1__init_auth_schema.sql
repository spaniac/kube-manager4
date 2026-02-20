-- =============================================
-- Schema: km_auth
-- Service: km-auth (인증/인가)
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_auth;
SET search_path TO km_auth;

-- ── 공통 함수 ──
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ── 사용자 ──
CREATE TABLE users (
    id                  BIGSERIAL       PRIMARY KEY,
    username            VARCHAR(50)     NOT NULL,
    email               VARCHAR(255)    NOT NULL,
    password_hash       VARCHAR(255),
    display_name        VARCHAR(100),
    avatar_url          VARCHAR(500),
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    last_login_at       TIMESTAMPTZ,
    password_changed_at TIMESTAMPTZ,
    failed_login_count  INTEGER         NOT NULL DEFAULT 0,
    locked_until        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT uq_users_username    UNIQUE (username),
    CONSTRAINT uq_users_email       UNIQUE (email),
    CONSTRAINT ck_users_status      CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED'))
);

CREATE INDEX idx_users_status ON users (status) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_email ON users (email) WHERE deleted_at IS NULL;

-- ── 역할 ──
CREATE TABLE roles (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(50)     NOT NULL,
    scope           VARCHAR(20)     NOT NULL,
    display_name    VARCHAR(100),
    description     TEXT,
    permissions     JSONB           NOT NULL DEFAULT '[]',
    is_built_in     BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_roles_name_scope  UNIQUE (name, scope),
    CONSTRAINT ck_roles_scope       CHECK (scope IN ('PLATFORM', 'WORKSPACE', 'CLUSTER', 'NAMESPACE'))
);

-- ── 역할 바인딩 ──
CREATE TABLE role_bindings (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    role_id         BIGINT          NOT NULL,
    scope_type      VARCHAR(20)     NOT NULL,
    scope_ref       VARCHAR(255),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_role_bindings_users   FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_bindings_roles   FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT uq_role_bindings         UNIQUE (user_id, role_id, scope_type, scope_ref),
    CONSTRAINT ck_role_bindings_scope   CHECK (scope_type IN ('PLATFORM', 'WORKSPACE', 'CLUSTER', 'NAMESPACE'))
);

CREATE INDEX idx_role_bindings_user ON role_bindings (user_id);
CREATE INDEX idx_role_bindings_scope ON role_bindings (scope_type, scope_ref);

-- ── 사용자 세션 ──
CREATE TABLE user_sessions (
    id                  BIGSERIAL       PRIMARY KEY,
    user_id             BIGINT          NOT NULL,
    refresh_token_hash  VARCHAR(255)    NOT NULL,
    ip_address          VARCHAR(45),
    user_agent          VARCHAR(500),
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    expires_at          TIMESTAMPTZ     NOT NULL,
    revoked_at          TIMESTAMPTZ,

    CONSTRAINT fk_user_sessions_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_user_sessions_user ON user_sessions (user_id) WHERE revoked_at IS NULL;
CREATE INDEX idx_user_sessions_expires ON user_sessions (expires_at) WHERE revoked_at IS NULL;

-- ── 트리거 ──
CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_roles_updated_at BEFORE UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

-- ── 기본 역할 시드 데이터 ──
INSERT INTO roles (name, scope, display_name, description, permissions, is_built_in) VALUES
('platform-admin', 'PLATFORM', '플랫폼 관리자', '전체 시스템 관리 권한',
 '[{"resource":"*","actions":["*"]}]', TRUE),
('cluster-admin', 'CLUSTER', '클러스터 관리자', '클러스터 관리 권한',
 '[{"resource":"clusters","actions":["*"]},{"resource":"nodes","actions":["read"]}]', TRUE),
('workspace-admin', 'WORKSPACE', '워크스페이스 관리자', '워크스페이스 관리 권한',
 '[{"resource":"workspaces","actions":["*"]},{"resource":"members","actions":["*"]}]', TRUE),
('workspace-member', 'WORKSPACE', '워크스페이스 멤버', '워크스페이스 기본 접근 권한',
 '[{"resource":"workspaces","actions":["read"]},{"resource":"resources","actions":["*"]}]', TRUE),
('workspace-viewer', 'WORKSPACE', '워크스페이스 뷰어', '워크스페이스 읽기 전용',
 '[{"resource":"workspaces","actions":["read"]},{"resource":"resources","actions":["read"]}]', TRUE);
