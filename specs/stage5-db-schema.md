# Stage 5: DB Schema Design

> KubeManager 각 서비스의 PostgreSQL 스키마를 상세 설계합니다. Schema-per-Service 패턴으로 서비스별 독립 스키마를 정의하며, Flyway 마이그레이션으로 관리합니다.

---

## 공통 규칙

### 네이밍 규칙 (Stage 1 참조)

| 대상 | 규칙 | 예시 |
|------|------|------|
| 테이블 | snake_case, 복수형 | `clusters`, `audit_logs` |
| 컬럼 | snake_case | `cluster_name`, `created_at` |
| PK | `id` (BIGSERIAL) | `id` |
| FK | `{참조테이블_단수}_id` | `cluster_id`, `user_id` |
| Boolean | `is_` 또는 `has_` 접두사 | `is_active`, `has_tunnel` |
| 시간 | `_at` 접미사 | `created_at`, `updated_at` |
| 인덱스 | `idx_{table}_{columns}` | `idx_clusters_status` |
| 유니크 제약 | `uq_{table}_{columns}` | `uq_clusters_name` |
| FK 제약 | `fk_{table}_{ref_table}` | `fk_role_bindings_users` |
| 체크 제약 | `ck_{table}_{condition}` | `ck_users_status` |

### 공통 컬럼 패턴

```sql
-- [RULE] 모든 테이블에 감사 컬럼 포함
created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()

-- [RULE] Soft Delete 대상 테이블에 추가
deleted_at  TIMESTAMPTZ          -- NULL이면 미삭제

-- [RULE] 낙관적 잠금 대상 테이블에 추가
version     INTEGER NOT NULL DEFAULT 0

-- [RULE] PK는 BIGSERIAL (auto-increment)
id          BIGSERIAL PRIMARY KEY
```

### updated_at 자동 갱신 트리거

```sql
-- 모든 스키마에 공통으로 생성
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 테이블별 트리거 등록 (예시)
CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

### Flyway 마이그레이션 규칙

```
파일 위치: km-{service}/src/main/resources/db/migration/
파일 네이밍: V{version}__{description}.sql

예시:
V1__init_schema.sql
V2__add_oauth_connections.sql
V3__add_api_keys.sql

[RULE] 반복 마이그레이션(R__)은 함수/뷰에만 사용
[RULE] 프로덕션 마이그레이션은 항상 롤백 스크립트 동반 (docs/rollback/)
[RULE] 대량 데이터 테이블 ALTER는 별도 마이그레이션으로 분리
```

---

## 1. km_auth 스키마

### 1.1 ER 다이어그램

```
┌──────────┐     ┌──────────────┐     ┌───────────┐
│  users   │──┐  │role_bindings │  ┌──│   roles   │
│          │  └─>│              │<─┘  │           │
└──────────┘     └──────────────┘     └───────────┘
     │
     │  ┌─────────────────────┐
     └─>│ oauth_connections   │
     │  └─────────────────────┘
     │
     │  ┌─────────────────────┐
     └─>│ api_keys            │
     │  └─────────────────────┘
     │
     └─>┌─────────────────────┐
        │ user_sessions       │
        └─────────────────────┘
```

### 1.2 DDL

```sql
-- =============================================
-- Schema: km_auth
-- Service: km-auth (인증/인가)
-- Migration: V1__init_auth_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_auth;
SET search_path TO km_auth;

-- ── 사용자 ──
CREATE TABLE users (
    id              BIGSERIAL       PRIMARY KEY,
    username        VARCHAR(50)     NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    password_hash   VARCHAR(255),                       -- OAuth 전용 사용자는 NULL 가능
    display_name    VARCHAR(100),
    avatar_url      VARCHAR(500),
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    last_login_at   TIMESTAMPTZ,
    password_changed_at TIMESTAMPTZ,
    failed_login_count  INTEGER     NOT NULL DEFAULT 0,
    locked_until    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,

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

-- permissions JSONB 구조:
-- [
--   { "resource": "clusters", "actions": ["create", "read", "update", "delete"] },
--   { "resource": "users",    "actions": ["read"] }
-- ]

-- ── 역할 바인딩 ──
CREATE TABLE role_bindings (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    role_id         BIGINT          NOT NULL,
    scope_type      VARCHAR(20)     NOT NULL,
    scope_ref       VARCHAR(255),                       -- workspace_id, cluster_id 등 (PLATFORM이면 NULL)
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_role_bindings_users   FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_bindings_roles   FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT uq_role_bindings         UNIQUE (user_id, role_id, scope_type, scope_ref),
    CONSTRAINT ck_role_bindings_scope   CHECK (scope_type IN ('PLATFORM', 'WORKSPACE', 'CLUSTER', 'NAMESPACE'))
);

CREATE INDEX idx_role_bindings_user ON role_bindings (user_id);
CREATE INDEX idx_role_bindings_scope ON role_bindings (scope_type, scope_ref);

-- ── OAuth 연결 ──
CREATE TABLE oauth_connections (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    provider        VARCHAR(30)     NOT NULL,           -- GITHUB, GOOGLE, KEYCLOAK
    provider_user_id VARCHAR(255)   NOT NULL,
    provider_username VARCHAR(255),
    access_token_encrypted  TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_oauth_connections_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_oauth_provider_user    UNIQUE (provider, provider_user_id)
);

CREATE INDEX idx_oauth_connections_user ON oauth_connections (user_id);

-- ── API 키 (서비스 계정용) ──
CREATE TABLE api_keys (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    name            VARCHAR(100)    NOT NULL,
    key_hash        VARCHAR(255)    NOT NULL,           -- BCrypt 해시
    key_prefix      VARCHAR(10)     NOT NULL,           -- "km_xxxx" (조회용)
    scopes          JSONB           NOT NULL DEFAULT '[]',
    expires_at      TIMESTAMPTZ,
    last_used_at    TIMESTAMPTZ,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_api_keys_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_api_keys_prefix UNIQUE (key_prefix)
);

CREATE INDEX idx_api_keys_user ON api_keys (user_id) WHERE is_active = TRUE;

-- ── 사용자 세션 (활성 세션 추적) ──
CREATE TABLE user_sessions (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL,
    ip_address      INET,
    user_agent      VARCHAR(500),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMPTZ     NOT NULL,
    revoked_at      TIMESTAMPTZ,

    CONSTRAINT fk_user_sessions_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_user_sessions_user ON user_sessions (user_id) WHERE revoked_at IS NULL;
CREATE INDEX idx_user_sessions_expires ON user_sessions (expires_at) WHERE revoked_at IS NULL;

-- ── 기본 역할 데이터 (시드) ──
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

-- ── 트리거 ──
CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_roles_updated_at BEFORE UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_oauth_connections_updated_at BEFORE UPDATE ON oauth_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 2. km_cluster 스키마

### 2.1 ER 다이어그램

```
┌──────────────┐     ┌────────────────────┐
│   clusters   │──┐  │ cluster_labels     │
│              │  └─>│                    │
└──────────────┘     └────────────────────┘
       │
       └────────────>┌────────────────────┐
                     │ cluster_status_log │
                     └────────────────────┘
```

### 2.2 DDL

```sql
-- =============================================
-- Schema: km_cluster
-- Service: km-cluster (클러스터 관리)
-- Migration: V1__init_cluster_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_cluster;
SET search_path TO km_cluster;

-- ── 클러스터 ──
CREATE TABLE clusters (
    id                  BIGSERIAL       PRIMARY KEY,
    name                VARCHAR(100)    NOT NULL,
    display_name        VARCHAR(200),
    description         TEXT,
    type                VARCHAR(20)     NOT NULL DEFAULT 'K8S',
    connection_type     VARCHAR(20)     NOT NULL DEFAULT 'DIRECT',
    kubeconfig_encrypted TEXT           NOT NULL,       -- AES-256 암호화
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
    version_num         INTEGER         NOT NULL DEFAULT 0,    -- 낙관적 잠금

    CONSTRAINT uq_clusters_name      UNIQUE (name),
    CONSTRAINT ck_clusters_type      CHECK (type IN ('K8S', 'KUBEEDGE')),
    CONSTRAINT ck_clusters_conn_type CHECK (connection_type IN ('DIRECT', 'TUNNEL')),
    CONSTRAINT ck_clusters_status    CHECK (status IN ('PENDING', 'CONNECTED', 'DISCONNECTED', 'DEGRADED'))
);

CREATE INDEX idx_clusters_status ON clusters (status) WHERE deleted_at IS NULL;
CREATE INDEX idx_clusters_type ON clusters (type) WHERE deleted_at IS NULL;

-- ── 클러스터 라벨 (다대다 태그) ──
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

-- ── Tunnel 설정 (Tunnel Proxy 사용 클러스터용) ──
CREATE TABLE tunnel_configs (
    id              BIGSERIAL       PRIMARY KEY,
    cluster_id      BIGINT          NOT NULL UNIQUE,
    tunnel_server_addr VARCHAR(255) NOT NULL,
    tunnel_token_encrypted TEXT     NOT NULL,
    agent_status    VARCHAR(20)     NOT NULL DEFAULT 'DISCONNECTED',
    last_agent_heartbeat TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_tunnel_configs_clusters FOREIGN KEY (cluster_id) REFERENCES clusters(id) ON DELETE CASCADE,
    CONSTRAINT ck_tunnel_agent_status CHECK (agent_status IN ('CONNECTED', 'DISCONNECTED'))
);

-- ── 트리거 ──
CREATE TRIGGER trg_clusters_updated_at BEFORE UPDATE ON clusters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_tunnel_configs_updated_at BEFORE UPDATE ON tunnel_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 3. km_workspace 스키마

### 3.1 DDL

```sql
-- =============================================
-- Schema: km_workspace
-- Service: km-workspace (워크스페이스 관리)
-- Migration: V1__init_workspace_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_workspace;
SET search_path TO km_workspace;

-- ── 워크스페이스 ──
CREATE TABLE workspaces (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    display_name    VARCHAR(200),
    description     TEXT,
    owner_id        BIGINT          NOT NULL,           -- km_auth.users.id 참조 (논리적 FK)
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT uq_workspaces_name   UNIQUE (name),
    CONSTRAINT ck_workspaces_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETING'))
);

CREATE INDEX idx_workspaces_owner ON workspaces (owner_id) WHERE deleted_at IS NULL;

-- ── 워크스페이스 멤버 ──
CREATE TABLE workspace_members (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL,
    user_id         BIGINT          NOT NULL,           -- km_auth.users.id (논리적 FK)
    role_id         BIGINT          NOT NULL,           -- km_auth.roles.id (논리적 FK)
    joined_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_workspace_members_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    CONSTRAINT uq_workspace_members UNIQUE (workspace_id, user_id)
);

CREATE INDEX idx_workspace_members_user ON workspace_members (user_id);

-- ── 네임스페이스 바인딩 ──
CREATE TABLE namespace_bindings (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL,
    cluster_id      BIGINT          NOT NULL,           -- km_cluster.clusters.id (논리적 FK)
    namespace       VARCHAR(253)    NOT NULL,           -- K8s namespace name (RFC 1123)
    is_managed      BOOLEAN         NOT NULL DEFAULT TRUE,  -- KM이 생성한 NS 여부
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_namespace_bindings_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    CONSTRAINT uq_namespace_bindings UNIQUE (cluster_id, namespace)
);

CREATE INDEX idx_namespace_bindings_workspace ON namespace_bindings (workspace_id);
CREATE INDEX idx_namespace_bindings_cluster ON namespace_bindings (cluster_id);

-- ── 워크스페이스 리소스 쿼터 ──
CREATE TABLE workspace_quotas (
    id              BIGSERIAL       PRIMARY KEY,
    workspace_id    BIGINT          NOT NULL UNIQUE,
    cpu_limit       VARCHAR(20),                        -- "10" (cores)
    memory_limit    VARCHAR(20),                        -- "32Gi"
    pod_limit       INTEGER,
    namespace_limit INTEGER         NOT NULL DEFAULT 5,
    storage_limit   VARCHAR(20),                        -- "100Gi"
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_workspace_quotas_workspaces FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE
);

-- ── 트리거 ──
CREATE TRIGGER trg_workspaces_updated_at BEFORE UPDATE ON workspaces
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_workspace_quotas_updated_at BEFORE UPDATE ON workspace_quotas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 4. km_monitor 스키마

### 4.1 DDL

```sql
-- =============================================
-- Schema: km_monitor
-- Service: km-monitor (모니터링)
-- Migration: V1__init_monitor_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_monitor;
SET search_path TO km_monitor;

-- ── 대시보드 ──
CREATE TABLE dashboards (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    description     TEXT,
    cluster_id      BIGINT,                             -- NULL이면 멀티클러스터 대시보드
    layout          JSONB           NOT NULL DEFAULT '{}',   -- 그리드 레이아웃 설정
    is_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT uq_dashboards_name_cluster UNIQUE (name, cluster_id)
);

CREATE INDEX idx_dashboards_cluster ON dashboards (cluster_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_dashboards_created_by ON dashboards (created_by) WHERE deleted_at IS NULL;

-- ── 대시보드 패널 ──
CREATE TABLE dashboard_panels (
    id              BIGSERIAL       PRIMARY KEY,
    dashboard_id    BIGINT          NOT NULL,
    panel_key       VARCHAR(50)     NOT NULL,           -- 프론트엔드 식별용 키
    title           VARCHAR(200)    NOT NULL,
    panel_type      VARCHAR(30)     NOT NULL,
    promql_query    TEXT            NOT NULL,
    position_x      INTEGER         NOT NULL DEFAULT 0,
    position_y      INTEGER         NOT NULL DEFAULT 0,
    width           INTEGER         NOT NULL DEFAULT 6,  -- 12-column grid 기준
    height          INTEGER         NOT NULL DEFAULT 4,
    options         JSONB           NOT NULL DEFAULT '{}',  -- 색상, 단위, 임계값 등
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT fk_dashboard_panels_dashboards FOREIGN KEY (dashboard_id) REFERENCES dashboards(id) ON DELETE CASCADE,
    CONSTRAINT uq_dashboard_panels_key UNIQUE (dashboard_id, panel_key),
    CONSTRAINT ck_dashboard_panels_type CHECK (panel_type IN (
        'LINE_CHART', 'AREA_CHART', 'STAT', 'TABLE', 'GAUGE', 'DONUT', 'BAR_CHART', 'HEATMAP'
    ))
);

CREATE INDEX idx_dashboard_panels_dashboard ON dashboard_panels (dashboard_id);

-- ── 알림 규칙 ──
CREATE TABLE alert_rules (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    description     TEXT,
    cluster_id      BIGINT          NOT NULL,
    promql_expr     TEXT            NOT NULL,
    severity        VARCHAR(20)     NOT NULL,
    duration        VARCHAR(20)     NOT NULL DEFAULT '5m',   -- PromQL for 절
    channel_id      BIGINT,                             -- km_notification 참조 (논리적 FK)
    labels          JSONB           NOT NULL DEFAULT '{}',
    annotations     JSONB           NOT NULL DEFAULT '{}',   -- summary, description 등
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_alert_rules_severity CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO'))
);

CREATE INDEX idx_alert_rules_cluster ON alert_rules (cluster_id) WHERE is_enabled = TRUE;
CREATE INDEX idx_alert_rules_severity ON alert_rules (severity) WHERE is_enabled = TRUE;

-- ── 알림 발생 이력 ──
CREATE TABLE alert_history (
    id              BIGSERIAL       PRIMARY KEY,
    rule_id         BIGINT,
    rule_name       VARCHAR(100)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    severity        VARCHAR(20)     NOT NULL,
    status          VARCHAR(20)     NOT NULL,           -- FIRING, RESOLVED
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

-- ── 프리셋 메트릭 쿼리 ──
CREATE TABLE metric_presets (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    category        VARCHAR(50)     NOT NULL,           -- cluster, node, workload, pod
    display_name    VARCHAR(200)    NOT NULL,
    promql_query    TEXT            NOT NULL,
    unit            VARCHAR(30),                        -- percent, bytes, cores, count
    description     TEXT,
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT uq_metric_presets_name UNIQUE (name)
);

-- ── 기본 프리셋 데이터 ──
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

-- ── 트리거 ──
CREATE TRIGGER trg_dashboards_updated_at BEFORE UPDATE ON dashboards
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_alert_rules_updated_at BEFORE UPDATE ON alert_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 5. km_logging 스키마

### 5.1 DDL

```sql
-- =============================================
-- Schema: km_logging
-- Service: km-logging (로깅/감사)
-- Migration: V1__init_logging_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_logging;
SET search_path TO km_logging;

-- ── 감사 로그 ──
-- 주의: 대량 데이터 테이블. 파티셔닝 적용.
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

-- 파티션별 인덱스 (자동 상속)
CREATE INDEX idx_audit_logs_user_created ON audit_logs (user_id, created_at DESC);
CREATE INDEX idx_audit_logs_cluster_created ON audit_logs (cluster_id, created_at DESC);
CREATE INDEX idx_audit_logs_action ON audit_logs (action, created_at DESC);
CREATE INDEX idx_audit_logs_resource ON audit_logs (resource_type, resource_name, created_at DESC);
CREATE INDEX idx_audit_logs_trace ON audit_logs (trace_id);

-- ── 감사 로그 보관 정책 ──
-- [RULE] 90일 이전 파티션은 자동 DROP (cron job으로 관리)
-- [RULE] 프로덕션은 S3/MinIO로 아카이브 후 DROP

-- ── 파티션 자동 생성 함수 ──
-- 매월 1일 자동 실행되는 pg_cron 작업
-- SELECT cron.schedule('create_audit_partition', '0 0 1 * *', $$
--   SELECT create_next_audit_partition();
-- $$);
```

---

## 6. km_devops 스키마

### 6.1 DDL

```sql
-- =============================================
-- Schema: km_devops
-- Service: km-devops (CI/CD)
-- Migration: V1__init_devops_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_devops;
SET search_path TO km_devops;

-- ── Git 자격증명 ──
CREATE TABLE git_credentials (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    workspace_id    BIGINT          NOT NULL,
    credential_type VARCHAR(20)     NOT NULL,           -- BASIC, SSH_KEY, TOKEN
    data_encrypted  TEXT            NOT NULL,           -- 암호화된 자격증명 데이터
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_git_credentials_name_workspace UNIQUE (name, workspace_id),
    CONSTRAINT ck_git_credentials_type CHECK (credential_type IN ('BASIC', 'SSH_KEY', 'TOKEN'))
);

-- ── Git 저장소 ──
CREATE TABLE git_repositories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    url             VARCHAR(500)    NOT NULL,
    provider        VARCHAR(20)     NOT NULL,           -- GITHUB, GITLAB, BITBUCKET, GENERIC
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

-- ── 파이프라인 (플랫폼 메타데이터) ──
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
    pipeline_file_path VARCHAR(500),                    -- "tekton/pipeline.yaml"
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

-- ── 파이프라인 실행 이력 ──
CREATE TABLE pipeline_runs (
    id              BIGSERIAL       PRIMARY KEY,
    pipeline_id     BIGINT          NOT NULL,
    run_name        VARCHAR(255)    NOT NULL,           -- K8s PipelineRun 리소스 이름
    status          VARCHAR(20)     NOT NULL DEFAULT 'RUNNING',
    trigger_type    VARCHAR(20)     NOT NULL,
    trigger_info    JSONB           NOT NULL DEFAULT '{}',  -- webhook payload, 스케줄 정보 등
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

-- ── Argo CD 앱 매핑 ──
CREATE TABLE argocd_applications (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    workspace_id    BIGINT          NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    argocd_name     VARCHAR(255)    NOT NULL,           -- Argo CD Application 이름
    git_repo_url    VARCHAR(500),
    git_path        VARCHAR(500),
    sync_status     VARCHAR(20),
    health_status   VARCHAR(20),
    last_synced_at  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_argocd_apps_workspace ON argocd_applications (workspace_id);

-- ── 트리거 ──
CREATE TRIGGER trg_git_credentials_updated_at BEFORE UPDATE ON git_credentials
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_git_repos_updated_at BEFORE UPDATE ON git_repositories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_pipelines_updated_at BEFORE UPDATE ON pipelines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_argocd_apps_updated_at BEFORE UPDATE ON argocd_applications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 7. km_appstore 스키마

### 7.1 DDL

```sql
-- =============================================
-- Schema: km_appstore
-- Service: km-appstore (앱 스토어)
-- Migration: V1__init_appstore_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_appstore;
SET search_path TO km_appstore;

-- ── Chart 레포지토리 ──
CREATE TABLE chart_repositories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    url             VARCHAR(500)    NOT NULL,
    repo_type       VARCHAR(10)     NOT NULL DEFAULT 'HELM',
    credential_encrypted TEXT,                          -- 인증이 필요한 레포
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    last_synced_at  TIMESTAMPTZ,
    sync_status     VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_chart_repos_name  UNIQUE (name),
    CONSTRAINT ck_chart_repos_type  CHECK (repo_type IN ('HELM', 'OCI')),
    CONSTRAINT ck_chart_repos_sync  CHECK (sync_status IN ('PENDING', 'SYNCING', 'SYNCED', 'FAILED'))
);

-- ── 앱 템플릿 (Helm Chart) ──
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

-- ── 앱 버전 ──
CREATE TABLE app_versions (
    id              BIGSERIAL       PRIMARY KEY,
    template_id     BIGINT          NOT NULL,
    chart_version   VARCHAR(50)     NOT NULL,
    app_version     VARCHAR(50),
    readme          TEXT,
    values_yaml     TEXT,                               -- 기본 values.yaml
    values_schema   JSONB,                              -- values.schema.json
    chart_url       VARCHAR(500)    NOT NULL,           -- Chart 다운로드 URL
    digest          VARCHAR(128),
    is_latest       BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_app_versions_templates FOREIGN KEY (template_id) REFERENCES app_templates(id) ON DELETE CASCADE,
    CONSTRAINT uq_app_versions UNIQUE (template_id, chart_version)
);

CREATE INDEX idx_app_versions_template ON app_versions (template_id, is_latest DESC);

-- ── 앱 릴리스 (설치된 앱) ──
CREATE TABLE app_releases (
    id              BIGSERIAL       PRIMARY KEY,
    release_name    VARCHAR(253)    NOT NULL,           -- Helm release name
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

-- ── 앱 카테고리 ──
CREATE TABLE app_categories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(50)     NOT NULL,
    display_name    VARCHAR(100)    NOT NULL,
    icon            VARCHAR(50),                        -- lucide 아이콘 이름
    description     TEXT,
    sort_order      INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT uq_app_categories_name UNIQUE (name)
);

INSERT INTO app_categories (name, display_name, icon, sort_order) VALUES
('database',     '데이터베이스',    'database',     1),
('messaging',    '메시징',          'message-circle', 2),
('monitoring',   '모니터링',        'activity',     3),
('logging',      '로깅',            'file-text',    4),
('networking',   '네트워킹',        'globe',        5),
('security',     '보안',            'shield',       6),
('storage',      '스토리지',        'hard-drive',   7),
('devtools',     '개발 도구',       'wrench',       8),
('ai-ml',        'AI/ML',           'brain',        9),
('other',        '기타',            'package',      99);

-- ── 트리거 ──
CREATE TRIGGER trg_chart_repos_updated_at BEFORE UPDATE ON chart_repositories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_app_templates_updated_at BEFORE UPDATE ON app_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_app_releases_updated_at BEFORE UPDATE ON app_releases
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 8. km_edge 스키마

### 8.1 DDL

```sql
-- =============================================
-- Schema: km_edge
-- Service: km-edge (엣지 관리)
-- Migration: V1__init_edge_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_edge;
SET search_path TO km_edge;

-- ── 엣지 노드 메타데이터 ──
-- K8s Node 정보는 API에서 조회하지만, 플랫폼 메타는 DB에 저장
CREATE TABLE edge_node_metadata (
    id              BIGSERIAL       PRIMARY KEY,
    node_name       VARCHAR(253)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    region          VARCHAR(100),
    location        VARCHAR(255),                       -- 물리적 위치
    description     TEXT,
    tags            JSONB           NOT NULL DEFAULT '[]',
    onboarding_token_hash VARCHAR(255),
    onboarding_token_expires_at TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_edge_node_meta UNIQUE (cluster_id, node_name)
);

CREATE INDEX idx_edge_node_meta_cluster ON edge_node_metadata (cluster_id);

-- ── 디바이스 모델 메타데이터 ──
CREATE TABLE device_model_metadata (
    id              BIGSERIAL       PRIMARY KEY,
    model_name      VARCHAR(253)    NOT NULL,
    cluster_id      BIGINT          NOT NULL,
    namespace       VARCHAR(253)    NOT NULL,
    display_name    VARCHAR(200),
    description     TEXT,
    protocol        VARCHAR(30),                        -- MQTT, MODBUS, BLUETOOTH, OPC_UA
    property_count  INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_device_model_meta UNIQUE (cluster_id, namespace, model_name)
);

-- ── 디바이스 메타데이터 ──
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

-- ── 트리거 ──
CREATE TRIGGER trg_edge_node_meta_updated_at BEFORE UPDATE ON edge_node_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_device_model_meta_updated_at BEFORE UPDATE ON device_model_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_device_meta_updated_at BEFORE UPDATE ON device_metadata
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 9. km_notification 스키마

### 9.1 DDL

```sql
-- =============================================
-- Schema: km_notification
-- Service: km-notification (알림)
-- Migration: V1__init_notification_schema.sql
-- =============================================

CREATE SCHEMA IF NOT EXISTS km_notification;
SET search_path TO km_notification;

-- ── 알림 채널 ──
CREATE TABLE notification_channels (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    channel_type    VARCHAR(20)     NOT NULL,
    config_encrypted TEXT           NOT NULL,           -- 채널 설정 (암호화)
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    is_verified     BOOLEAN         NOT NULL DEFAULT FALSE,  -- 테스트 발송 성공 여부
    created_by      BIGINT          NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_notification_channels_name UNIQUE (name),
    CONSTRAINT ck_notification_channel_type CHECK (channel_type IN ('EMAIL', 'SLACK', 'WEBHOOK', 'TELEGRAM'))
);

-- ── 알림 구독 ──
CREATE TABLE notification_subscriptions (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    event_pattern   VARCHAR(255)    NOT NULL,           -- "cluster.*", "monitor.alert.critical"
    channel_id      BIGINT          NOT NULL,
    is_enabled      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_subscriptions_channels FOREIGN KEY (channel_id) REFERENCES notification_channels(id) ON DELETE CASCADE,
    CONSTRAINT uq_subscriptions UNIQUE (user_id, event_pattern, channel_id)
);

CREATE INDEX idx_subscriptions_user ON notification_subscriptions (user_id) WHERE is_enabled = TRUE;
CREATE INDEX idx_subscriptions_event ON notification_subscriptions (event_pattern) WHERE is_enabled = TRUE;

-- ── 알림 발송 이력 ──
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

    CONSTRAINT fk_notification_history_channels FOREIGN KEY (channel_id) REFERENCES notification_channels(id) ON DELETE SET NULL,
    CONSTRAINT ck_notification_history_status CHECK (status IN ('PENDING', 'SENT', 'FAILED', 'RETRYING'))
) PARTITION BY RANGE (created_at);

-- 월별 파티션 (감사 로그와 동일 패턴)
CREATE TABLE notification_history_2026_01 PARTITION OF notification_history
    FOR VALUES FROM ('2026-01-01') TO ('2026-02-01');
CREATE TABLE notification_history_2026_02 PARTITION OF notification_history
    FOR VALUES FROM ('2026-02-01') TO ('2026-03-01');
CREATE TABLE notification_history_2026_03 PARTITION OF notification_history
    FOR VALUES FROM ('2026-03-01') TO ('2026-04-01');

CREATE INDEX idx_notification_history_channel ON notification_history (channel_id, created_at DESC);
CREATE INDEX idx_notification_history_event ON notification_history (event_type, created_at DESC);
CREATE INDEX idx_notification_history_status ON notification_history (status) WHERE status IN ('PENDING', 'RETRYING');

-- ── 인앱 알림 (사용자별) ──
CREATE TABLE in_app_notifications (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    title           VARCHAR(500)    NOT NULL,
    message         TEXT            NOT NULL,
    severity        VARCHAR(20)     NOT NULL DEFAULT 'INFO',
    event_type      VARCHAR(100),
    link            VARCHAR(500),                       -- 클릭 시 이동할 경로
    is_read         BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_in_app_severity CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO'))
);

CREATE INDEX idx_in_app_notifications_user ON in_app_notifications (user_id, is_read, created_at DESC);

-- ── 알림 무음 설정 ──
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

-- ── 알림 템플릿 ──
CREATE TABLE notification_templates (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    channel_type    VARCHAR(20)     NOT NULL,
    title_template  VARCHAR(500)    NOT NULL,           -- Go template 형식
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

-- ── 트리거 ──
CREATE TRIGGER trg_notification_channels_updated_at BEFORE UPDATE ON notification_channels
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_notification_subscriptions_updated_at BEFORE UPDATE ON notification_subscriptions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
CREATE TRIGGER trg_notification_templates_updated_at BEFORE UPDATE ON notification_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
```

---

## 부록 A: 스키마 요약

| 스키마 | 테이블 수 | 주요 테이블 | 파티셔닝 |
|--------|-----------|------------|----------|
| km_auth | 6 | users, roles, role_bindings | - |
| km_cluster | 4 | clusters, cluster_labels, tunnel_configs | - |
| km_workspace | 4 | workspaces, workspace_members, namespace_bindings | - |
| km_monitor | 5 | dashboards, dashboard_panels, alert_rules, alert_history | - |
| km_logging | 1 | audit_logs | 월별 RANGE |
| km_devops | 5 | pipelines, pipeline_runs, git_repositories | - |
| km_appstore | 5 | app_templates, app_versions, app_releases | - |
| km_edge | 3 | edge_node_metadata, device_metadata | - |
| km_notification | 6 | notification_channels, notification_history, in_app_notifications | 월별 RANGE |

## 부록 B: 인덱스 전략 요약

```
[RULE] PK는 B-Tree (기본)
[RULE] 외래 키 컬럼에는 항상 인덱스 생성
[RULE] 자주 조회하는 상태(status) 컬럼에는 부분 인덱스 (WHERE 조건)
[RULE] JSONB 검색이 필요한 컬럼에는 GIN 인덱스
[RULE] 시간 범위 검색 컬럼에는 BRIN 인덱스 고려 (대량 데이터)
[RULE] 복합 인덱스는 카디널리티 높은 컬럼을 앞에 배치
[RULE] Soft Delete 테이블은 WHERE deleted_at IS NULL 부분 인덱스
```

## 부록 C: 서비스 간 데이터 참조 규칙

```
[RULE] 서비스 간 FK는 물리적 FK 제약 생성하지 않음 (논리적 FK)
[RULE] 서비스 간 데이터 참조는 ID를 저장하고 API로 조회
[RULE] 비정규화가 필요한 경우 이벤트 기반으로 로컬 복사본 유지
[RULE] 참조 데이터 삭제 시 이벤트로 통지하여 정리

예시:
- km_workspace.workspaces.owner_id → km_auth.users.id (논리적 참조)
- km_devops.pipelines.workspace_id → km_workspace.workspaces.id (논리적 참조)
- km_monitor.alert_rules.cluster_id → km_cluster.clusters.id (논리적 참조)

삭제 처리:
- km-cluster에서 ClusterDeregistered 이벤트 발행
- km-workspace: 해당 cluster의 namespace_bindings 정리
- km-monitor: 해당 cluster의 dashboards, alert_rules 비활성화
- km-devops: 해당 cluster의 pipelines 비활성화
```
