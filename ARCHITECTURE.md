# KubeManager - 웹 기반 K8s/KubeEdge 관리 플랫폼 기획서

## 1. 프로젝트 개요

KubeSphere의 LuBan 아키텍처를 참고하되, **마이크로커널 + 확장 기반** 설계로 Java 21+ 백엔드와 React 프론트엔드를 결합한 풀 플랫폼 K8s/KubeEdge 관리 도구.

- **타겟 사용자**: 개발자 + DevOps 엔지니어
- **기능 범위**: 풀 플랫폼 (멀티클러스터, CI/CD, 앱 스토어, RBAC, 모니터링, 엣지 컴퓨팅)
- **배포 환경**: KubeEdge Cloud Side (또는 K8s) 위에 배포하여 K8s/KubeEdge 관리

---

## 2. 시스템 아키텍처

```
┌─────────────────────────────────────────────────────────────────────┐
│                          Browser (React SPA)                        │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ ┌────────────┐ │
│  │ Dashboard│ │ Resource │ │ Terminal │ │  YAML  │ │  Monaco    │ │
│  │ (Charts) │ │ Tables   │ │ (xterm)  │ │ Editor │ │  Editor    │ │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └───┬────┘ └─────┬──────┘ │
│       │             │            │            │            │        │
│  ┌────┴─────────────┴────────────┴────────────┴────────────┴──────┐ │
│  │      TanStack Query (서버 상태) + Zustand (클라이언트 상태)      │ │
│  └──────────────────────┬─────────────────────────────────────────┘ │
│                    SSE / WebSocket                                   │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────┴───────────────────────────────────────────┐
│                     API Gateway (Spring Cloud Gateway)               │
│                  인증/인가, 라우팅, Rate Limiting                     │
└──┬──────────┬──────────┬──────────┬──────────┬──────────┬───────────┘
   │          │          │          │          │          │
┌──┴───┐ ┌───┴───┐ ┌───┴────┐ ┌───┴───┐ ┌───┴────┐ ┌──┴───────┐
│Auth  │ │Cluster│ │Resource│ │Monitor│ │DevOps  │ │Edge      │
│Svc   │ │Svc    │ │Svc     │ │Svc    │ │Svc     │ │Svc       │
│      │ │       │ │        │ │       │ │        │ │          │
│OAuth2│ │멀티   │ │K8s     │ │Prome- │ │CI/CD   │ │KubeEdge  │
│RBAC  │ │클러스 │ │리소스  │ │theus  │ │파이프  │ │엣지 노드 │
│JWT   │ │터관리 │ │CRUD    │ │연동   │ │라인    │ │디바이스  │
└──┬───┘ └───┬───┘ └───┬────┘ └───┬───┘ └───┬────┘ └──┬───────┘
   │         │         │          │          │         │
┌──┴─────────┴─────────┴──────────┴──────────┴─────────┴──────────┐
│                   Fabric8 Kubernetes Client (7.5.x)              │
│              + JDK HttpClient (Virtual Thread 호환)               │
│              + SharedIndexInformer (실시간 Watch)                  │
└──────────────────────────┬──────────────────────────────────────┘
                           │
         ┌─────────────────┼─────────────────┐
         │                 │                 │
    ┌────┴────┐      ┌────┴────┐      ┌────┴────┐
    │Host     │      │Member   │      │Edge     │
    │Cluster  │      │Cluster  │      │Cluster  │
    │(K8s API)│      │(K8s API)│      │(KubeEdge│
    │         │      │         │      │CloudCore)│
    └─────────┘      └─────────┘      └─────────┘
```

---

## 3. 기술 스택

### 3.1 프론트엔드

| 영역 | 기술 | 선택 이유 |
|------|------|-----------|
| **프레임워크** | React 19 + TypeScript | 생태계 규모, KubeSphere/Headlamp 참고 |
| **UI 라이브러리** | shadcn/ui (Radix + Tailwind) | 커스터마이징 자유도, 복잡한 대시보드에 적합 |
| **데이터 테이블** | TanStack Table v8 + TanStack Virtual | 서버사이드 페이징/정렬/필터, 대량 리소스 가상화 |
| **차트** | shadcn/ui Charts (Recharts) + Tremor | CPU/메모리 그래프, KPI 카드, 클러스터 개요 |
| **폼** | React Hook Form + Zod | 스키마 기반 검증, K8s 리소스 생성 폼 |
| **YAML 편집기** | @monaco-editor/react + monaco-yaml | K8s JSON Schema 자동완성/검증, CRD 지원 |
| **터미널** | @xterm/xterm + addon-fit/attach | Pod exec, 로그 스트리밍 |
| **서버 상태** | TanStack Query v5 | K8s API 캐싱, Watch 이벤트 연동, 낙관적 업데이트 |
| **클라이언트 상태** | Zustand (persist) | 클러스터 컨텍스트, UI 설정, 테마 |
| **URL 상태** | nuqs | 필터/정렬/페이지네이션 공유 가능한 URL |
| **빌드** | Vite | 빠른 HMR, 프로덕션 빌드 |
| **스타일** | Tailwind CSS v4 | shadcn/ui 네이티브 |

### 3.2 백엔드

| 영역 | 기술 | 선택 이유 |
|------|------|-----------|
| **언어** | Java 21+ (LTS) | Virtual Threads, Pattern Matching, Records |
| **프레임워크** | Spring Boot 3.4+ | 엔터프라이즈 안정성, 방대한 생태계 |
| **API Gateway** | Spring Cloud Gateway | 라우팅, 인증, Rate Limiting |
| **K8s 클라이언트** | Fabric8 kubernetes-client 7.5.x | 플루언트 DSL, CRD 지원, 확장 생태계 |
| **HTTP 클라이언트** | fabric8 kubernetes-httpclient-jdk | Virtual Thread 호환 (OkHttp 핀닝 방지) |
| **실시간 스트리밍** | SSE (Spring WebFlux) + WebSocket | Watch 이벤트 → SSE, Pod exec → WebSocket |
| **보안** | Spring Security + OAuth2/OIDC + JWT | 플랫폼 인증 + K8s Impersonation RBAC |
| **ORM** | Spring Data JPA + Hibernate | 플랫폼 메타데이터 관리 |
| **캐시** | Redis (Lettuce) | 세션, K8s 리소스 캐시, Pub/Sub |
| **메시징** | Apache Kafka or RabbitMQ | 서비스 간 이벤트, 감사 로그 |
| **문서** | SpringDoc OpenAPI 3 | 자동 API 문서화 |
| **테스트** | Fabric8 MockServer + JUnit 5 + Testcontainers | K8s API 모킹, 통합 테스트 |

### 3.3 인프라/데이터

| 영역 | 기술 | 용도 |
|------|------|------|
| **RDBMS** | PostgreSQL 16 | 사용자, 클러스터 메타, 감사 로그, RBAC |
| **캐시/세션** | Redis 7 | JWT 세션, 리소스 캐시, Pub/Sub |
| **오브젝트 스토리지** | MinIO | Helm 차트, 아티팩트, 백업 |
| **모니터링** | Prometheus + Grafana | 클러스터 메트릭 수집/시각화 |
| **로깅** | Fluent Bit + Elasticsearch (or Loki) | 로그 수집/검색 |
| **컨테이너 레지스트리** | Harbor (선택) | 프라이빗 이미지 레지스트리 |

---

## 4. 서비스 구성 (마이크로서비스)

### 4.1 Core Services (마이크로커널)

#### `km-gateway` - API Gateway
- Spring Cloud Gateway 기반
- JWT 토큰 검증, 라우팅, Rate Limiting
- SSE/WebSocket 프록시 지원
- 서비스별 라우트 자동 등록

#### `km-auth` - 인증/인가 서비스
- OAuth2/OIDC Provider (Keycloak 연동 또는 자체 구현)
- JWT 발급/검증
- 2단계 RBAC:
  - **플랫폼 레벨**: Platform Admin, Cluster Admin, Workspace Member 등
  - **K8s 레벨**: Fabric8 Impersonation으로 실제 K8s RBAC 위임
- LDAP/AD 연동 지원
- 감사 로그 생성

#### `km-console` - 프론트엔드 서빙
- React SPA 정적 파일 서빙 (Nginx 또는 Spring Static Resources)
- BFF (Backend for Frontend) 패턴으로 API 집계

### 4.2 Platform Services

#### `km-cluster` - 클러스터 관리 서비스
- 멀티 클러스터 레지스트리 (클러스터 등록/해제/상태 관리)
- 클러스터별 Fabric8 KubernetesClient 풀 관리
- 접속 방식: Direct Connection + Tunnel Proxy (KubeSphere Tower 참고)
- 클러스터 헬스체크 (Virtual Threads로 병렬 수행)
- 클러스터별 SharedIndexInformer 관리

```java
// 멀티 클러스터 클라이언트 레지스트리 예시
public class ClusterRegistry {
    private final ConcurrentHashMap<String, ManagedCluster> clusters = new ConcurrentHashMap<>();

    public void register(String id, String kubeConfig) {
        Config config = Config.fromKubeconfig(kubeConfig);
        KubernetesClient client = new KubernetesClientBuilder()
            .withConfig(config)
            .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
            .build();
        clusters.put(id, new ManagedCluster(id, client));
    }

    public <T> Map<String, T> fanOut(Function<KubernetesClient, T> op) {
        return clusters.entrySet().parallelStream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> op.apply(e.getValue().client())
            ));
    }

    record ManagedCluster(String id, KubernetesClient client) {}
}
```

#### `km-resource` - K8s 리소스 관리 서비스
- 모든 K8s 리소스 CRUD (Pod, Deployment, Service, ConfigMap, Secret...)
- CRD 리소스 동적 관리
- YAML 적용/검증 (dry-run 지원)
- SharedIndexInformer 기반 실시간 Watch → SSE 스트림
- SelfSubjectAccessReview로 RBAC 기반 UI 액션 표시/숨김

#### `km-workspace` - 워크스페이스/프로젝트 서비스
- 멀티 테넌트 워크스페이스 관리
- 워크스페이스 → K8s Namespace 매핑
- 리소스 쿼터 관리
- 멤버 초대/역할 할당

### 4.3 Extension Services

#### `km-monitor` - 모니터링 서비스
- Prometheus API 프록시 (PromQL 쿼리 실행)
- 클러스터/노드/워크로드/Pod/컨테이너 레벨 메트릭
- 커스텀 대시보드 생성/저장
- 알림 규칙 관리 (Alertmanager 연동)
- 멀티클러스터 메트릭 집계

#### `km-logging` - 로깅 서비스
- Fluent Bit → Elasticsearch/Loki 연동
- 로그 검색/필터 API
- Pod 실시간 로그 스트리밍 (SSE)
- 감사 로그 조회

#### `km-devops` - CI/CD 서비스
- 파이프라인 정의/실행 (Tekton CRD 기반 권장)
- Git 저장소 연동 (GitHub, GitLab, Bitbucket)
- 빌드 로그 스트리밍
- Argo CD 연동 (GitOps CD)
- 이미지 빌드 (Kaniko 기반 Source-to-Image)

#### `km-appstore` - 앱 스토어 서비스
- Helm Chart 레포지토리 관리
- 앱 템플릿 등록/배포/업그레이드
- MinIO 기반 차트 저장소
- 앱 카탈로그 검색

#### `km-edge` - 엣지 관리 서비스
- KubeEdge CloudCore 관리
- 엣지 노드 등록/상태 모니터링
- 엣지 디바이스 관리 (DeviceTwin)
- CloudStream 터널 관리 (로그/메트릭 프록시)
- 엣지 앱 배포 관리

#### `km-notification` - 알림 서비스
- 멀티 채널 알림 (이메일, Slack, 웹훅, Telegram)
- 알림 규칙 관리
- 알림 히스토리

---

## 5. 프론트엔드 화면 구성

```
┌─────────────────────────────────────────────────────────┐
│ Header: [클러스터 선택] [네임스페이스 선택]  [사용자] [알림]│
├────────┬────────────────────────────────────────────────┤
│        │                                                │
│  Side  │  Main Content Area                             │
│  bar   │                                                │
│        │  ┌──────────────────────────────────────────┐  │
│ 대시보드│  │  Dashboard / Resource List / Detail       │  │
│ 클러스터│  │                                          │  │
│ 워크로드│  │  [테이블 뷰] [YAML 뷰] [이벤트 뷰]       │  │
│ 서비스  │  │                                          │  │
│ 스토리지│  └──────────────────────────────────────────┘  │
│ 설정   │                                                │
│ 모니터링│  ┌──────────────────────────────────────────┐  │
│ 로깅   │  │  Terminal / Log Viewer (하단 패널)        │  │
│ CI/CD  │  │  [xterm.js 터미널 | 로그 스트림]          │  │
│ 앱스토어│  └──────────────────────────────────────────┘  │
│ 엣지   │                                                │
│ 접근제어│                                                │
│ 설정   │                                                │
└────────┴────────────────────────────────────────────────┘
```

### 주요 페이지

| 페이지 | 핵심 기능 |
|--------|-----------|
| **대시보드** | 클러스터 개요, CPU/메모리 사용률 차트, Pod 상태 분포, 최근 이벤트 |
| **클러스터 관리** | 멀티 클러스터 목록, 등록/해제, 노드 목록, 헬스 상태 |
| **워크로드** | Deployment, StatefulSet, DaemonSet, Job, CronJob CRUD |
| **서비스/네트워킹** | Service, Ingress, NetworkPolicy 관리 |
| **스토리지** | PV, PVC, StorageClass 관리 |
| **설정** | ConfigMap, Secret 관리 (민감 데이터 마스킹) |
| **모니터링** | Prometheus 메트릭 대시보드, 커스텀 패널, 알림 규칙 |
| **로깅** | 로그 검색/필터, 실시간 Pod 로그 스트리밍 |
| **CI/CD** | 파이프라인 목록/실행/로그, GitOps 상태 |
| **앱 스토어** | Helm 차트 카탈로그, 원클릭 설치 |
| **엣지 컴퓨팅** | 엣지 노드 목록, 디바이스 관리, 엣지 앱 배포 |
| **접근 제어** | 사용자/역할/워크스페이스 관리, RBAC 정책 |

---

## 6. 실시간 통신 아키텍처

```
                    K8s Watch Event Flow
                    ═══════════════════

K8s API Server                    Java Backend                    Browser
     │                                │                              │
     │──── Watch (HTTP chunked) ────>│                              │
     │     SharedIndexInformer       │                              │
     │     (자동 재연결, 캐시)        │                              │
     │                                │── SSE (text/event-stream) ──>│
     │                                │   TanStack Query 캐시 갱신   │
     │                                │                              │

                    Pod Exec Flow
                    ═════════════

Browser                           Java Backend                   K8s API
  │                                    │                            │
  │── WebSocket (stdin/stdout) ──────>│                            │
  │   xterm.js AttachAddon           │── SPDY/WS (exec API) ────>│
  │                                    │                            │
  │<── WebSocket (stdout/stderr) ─────│<── SPDY (stdout) ──────── │
```

| 용도 | 프로토콜 | 이유 |
|------|----------|------|
| 리소스 Watch (Pod, Deployment 등) | **SSE** | 단방향, HTTP 호환, 자동 재연결 |
| Pod exec / attach | **WebSocket** | 양방향 stdin/stdout 필요 |
| Pod 로그 스트리밍 | **SSE** | 단방향, follow=true |
| 메트릭 업데이트 | **Polling (TanStack Query refetchInterval)** | 30초 간격이면 충분 |

---

## 7. 멀티 클러스터 & 엣지 연결 아키텍처

```
┌──────────────┐     Direct Connection      ┌──────────────┐
│ Host Cluster │ ◄────────────────────────► │ Member       │
│ (KubeManager │     (kube-apiserver 직접)   │ Cluster A    │
│  배포 위치)   │                            │ (같은 VPC)   │
└──────┬───────┘                            └──────────────┘
       │
       │  Tunnel Proxy (SSH over HTTP)
       │  (방화벽/NAT 뒤 클러스터용)
       ▼
┌──────────────┐                            ┌──────────────┐
│ Tunnel Server│ ◄── outbound connection ── │ Tunnel Agent │
│ (Host측)     │     (Agent가 먼저 연결)     │ (Member측)   │
└──────────────┘                            └──────┬───────┘
                                                   │
                                            ┌──────┴───────┐
                                            │ Member       │
                                            │ Cluster B    │
                                            │ (원격/온프레) │
                                            └──────────────┘

┌──────────────┐     KubeEdge CloudStream   ┌──────────────┐
│ Host Cluster │ ◄── WebSocket/QUIC ──────► │ Edge Node    │
│ (CloudCore)  │     (엣지 터널링)           │ (EdgeCore)   │
│              │                            │ IoT 디바이스  │
└──────────────┘                            └──────────────┘
```

---

## 8. 데이터 모델 (핵심 엔티티)

```sql
-- Platform DB (PostgreSQL)

-- 사용자 관리
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- 역할 관리
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    scope VARCHAR(20) NOT NULL, -- PLATFORM, WORKSPACE, NAMESPACE
    description TEXT,
    permissions JSONB NOT NULL DEFAULT '[]'
);

-- 역할 바인딩
CREATE TABLE role_bindings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    role_id BIGINT REFERENCES roles(id),
    scope_type VARCHAR(20) NOT NULL, -- PLATFORM, WORKSPACE, CLUSTER, NAMESPACE
    scope_ref VARCHAR(255), -- workspace_id, cluster_id, namespace name
    UNIQUE(user_id, role_id, scope_type, scope_ref)
);

-- 클러스터 레지스트리
CREATE TABLE clusters (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    display_name VARCHAR(200),
    type VARCHAR(20) NOT NULL, -- K8S, KUBEEDGE
    connection_type VARCHAR(20) NOT NULL, -- DIRECT, TUNNEL
    kubeconfig_encrypted TEXT NOT NULL,
    api_server_url VARCHAR(500),
    status VARCHAR(20) DEFAULT 'PENDING',
    version VARCHAR(50),
    node_count INT DEFAULT 0,
    last_heartbeat TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

-- 워크스페이스
CREATE TABLE workspaces (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    display_name VARCHAR(200),
    description TEXT,
    owner_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT NOW()
);

-- 워크스페이스 멤버
CREATE TABLE workspace_members (
    workspace_id BIGINT REFERENCES workspaces(id),
    user_id BIGINT REFERENCES users(id),
    role_id BIGINT REFERENCES roles(id),
    PRIMARY KEY (workspace_id, user_id)
);

-- 감사 로그
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    cluster_id BIGINT,
    action VARCHAR(20) NOT NULL, -- CREATE, UPDATE, DELETE, EXEC
    resource_type VARCHAR(50),
    resource_name VARCHAR(255),
    namespace VARCHAR(255),
    request_body JSONB,
    response_code INT,
    ip_address INET,
    created_at TIMESTAMP DEFAULT NOW()
);

-- 앱 템플릿
CREATE TABLE app_templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    display_name VARCHAR(200),
    description TEXT,
    chart_url VARCHAR(500),
    icon_url VARCHAR(500),
    category VARCHAR(50),
    version VARCHAR(50),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

-- CI/CD 파이프라인
CREATE TABLE pipelines (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    workspace_id BIGINT REFERENCES workspaces(id),
    git_repo_url VARCHAR(500),
    git_branch VARCHAR(100) DEFAULT 'main',
    pipeline_type VARCHAR(20), -- TEKTON, ARGOCD
    config JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'IDLE',
    last_run_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

-- 알림 채널
CREATE TABLE notification_channels (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL, -- EMAIL, SLACK, WEBHOOK, TELEGRAM
    config JSONB NOT NULL,
    enabled BOOLEAN DEFAULT TRUE
);

-- 알림 규칙
CREATE TABLE alert_rules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cluster_id BIGINT REFERENCES clusters(id),
    promql TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL, -- CRITICAL, WARNING, INFO
    channel_id BIGINT REFERENCES notification_channels(id),
    duration VARCHAR(20) DEFAULT '5m',
    enabled BOOLEAN DEFAULT TRUE
);

-- 인덱스
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id, created_at DESC);
CREATE INDEX idx_audit_logs_cluster ON audit_logs(cluster_id, created_at DESC);
CREATE INDEX idx_clusters_status ON clusters(status);
CREATE INDEX idx_pipelines_workspace ON pipelines(workspace_id);
```

---

## 9. Java 21+ 핵심 활용 패턴

### Virtual Threads (가장 중요)

```java
// Spring Boot 설정
// application.properties
// spring.threads.virtual.enabled=true

// Fabric8 클라이언트에 Virtual Thread Executor 설정
KubernetesClient client = new KubernetesClientBuilder()
    .withConfig(config)
    .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
    .build();
```

### Sealed Classes + Pattern Matching (도메인 모델링)

```java
public sealed interface ClusterState
    permits ClusterState.Connected, ClusterState.Disconnected,
            ClusterState.Degraded, ClusterState.Unreachable {

    record Connected(String version, int nodeCount) implements ClusterState {}
    record Disconnected(Instant since, String reason) implements ClusterState {}
    record Degraded(List<String> unhealthyComponents) implements ClusterState {}
    record Unreachable(Instant lastSeen, Exception cause) implements ClusterState {}
}

public String describeCluster(ClusterState state) {
    return switch (state) {
        case ClusterState.Connected(var ver, var nodes) ->
            "Healthy: %s with %d nodes".formatted(ver, nodes);
        case ClusterState.Disconnected(var since, var reason) ->
            "Down since %s: %s".formatted(since, reason);
        case ClusterState.Degraded(var components) ->
            "Degraded: %s unhealthy".formatted(String.join(", ", components));
        case ClusterState.Unreachable(var last, _) ->
            "Unreachable since %s".formatted(last);
    };
}
```

### SSE 실시간 이벤트 스트리밍

```java
@RestController
public class KubernetesEventController {

    @GetMapping(value = "/api/watch/pods", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<PodEvent>> streamPodEvents(
            @RequestParam String cluster,
            @RequestParam(defaultValue = "") String namespace) {
        return podEventSink.asFlux()
            .filter(e -> e.clusterId().equals(cluster))
            .filter(e -> namespace.isEmpty() || e.namespace().equals(namespace))
            .map(event -> ServerSentEvent.<PodEvent>builder()
                .id(event.resourceVersion())
                .event(event.type().name())
                .data(event)
                .build());
    }
}
```

### 2단계 RBAC (플랫폼 + K8s Impersonation)

```java
// K8s API 호출 시 사용자 impersonation
RequestConfig requestConfig = new RequestConfigBuilder()
    .withImpersonateUsername("jane@example.com")
    .withImpersonateGroups("developers", "team-alpha")
    .build();

// 권한 확인
SelfSubjectAccessReview review = client.authorization().v1()
    .selfSubjectAccessReview()
    .create(new SelfSubjectAccessReviewBuilder()
        .withNewSpec()
            .withNewResourceAttributes()
                .withNamespace("production")
                .withVerb("create")
                .withGroup("apps")
                .withResource("deployments")
            .endResourceAttributes()
        .endSpec()
        .build());

boolean allowed = review.getStatus().getAllowed();
```

---

## 10. 개발 로드맵 (단계별)

### Phase 1: Core Platform (MVP) - ~3개월
- [ ] `km-auth`: 사용자 인증 (JWT), 기본 RBAC
- [ ] `km-gateway`: API 라우팅, 인증 필터
- [ ] `km-cluster`: 단일 클러스터 연결, 헬스체크
- [ ] `km-resource`: 기본 K8s 리소스 CRUD (Pod, Deployment, Service, ConfigMap)
- [ ] 프론트엔드: 로그인, 대시보드, 리소스 목록/상세/YAML 편집, Pod 터미널

### Phase 2: Multi-Cluster & Monitoring - ~2개월
- [ ] `km-cluster`: 멀티 클러스터 등록, Tunnel Proxy
- [ ] `km-monitor`: Prometheus 연동, 메트릭 대시보드
- [ ] `km-logging`: 로그 검색, 실시간 로그 스트리밍
- [ ] 프론트엔드: 클러스터 전환, 모니터링 차트, 로그 뷰어

### Phase 3: Workspace & RBAC - ~2개월
- [ ] `km-workspace`: 멀티 테넌트 워크스페이스
- [ ] `km-auth`: 2단계 RBAC 완성, OIDC 연동
- [ ] `km-notification`: 알림 채널 및 규칙
- [ ] 프론트엔드: 워크스페이스 관리, 접근 제어 UI

### Phase 4: DevOps & App Store - ~2개월
- [ ] `km-devops`: Tekton 파이프라인, Argo CD 연동
- [ ] `km-appstore`: Helm 차트 관리, 앱 카탈로그
- [ ] 프론트엔드: CI/CD 파이프라인 UI, 앱 스토어

### Phase 5: Edge Computing - ~2개월
- [ ] `km-edge`: KubeEdge CloudCore 관리, 엣지 노드 온보딩
- [ ] 엣지 디바이스 관리, CloudStream 터널
- [ ] 프론트엔드: 엣지 노드 대시보드, 디바이스 관리 UI

---

## 11. 프로젝트 구조

```
kube-manager/
├── km-gateway/              # Spring Cloud Gateway
├── km-auth/                 # 인증/인가 서비스
├── km-cluster/              # 클러스터 관리
├── km-resource/             # K8s 리소스 CRUD
├── km-workspace/            # 워크스페이스/테넌트
├── km-monitor/              # 모니터링
├── km-logging/              # 로깅
├── km-devops/               # CI/CD
├── km-appstore/             # 앱 스토어
├── km-edge/                 # 엣지 관리
├── km-notification/         # 알림
├── km-common/               # 공통 라이브러리 (DTO, utils, K8s client config)
├── km-console/              # React 프론트엔드
│   ├── src/
│   │   ├── components/      # shadcn/ui 기반 공통 컴포넌트
│   │   ├── features/        # 기능별 모듈 (cluster, workload, monitor...)
│   │   ├── hooks/           # 커스텀 훅 (useK8sWatch, useClusterContext...)
│   │   ├── stores/          # Zustand 스토어
│   │   ├── lib/             # API 클라이언트, 유틸리티
│   │   └── app/             # 라우팅, 레이아웃
│   └── package.json
├── deploy/                  # Helm 차트, K8s 매니페스트
│   ├── helm/
│   └── docker/
├── build.gradle.kts         # Gradle 멀티모듈 루트
├── settings.gradle.kts      # 모듈 포함 설정
└── gradle/libs.versions.toml # Version Catalog
```

---

## 12. 핵심 기술 선택 근거

| 결정 | 근거 |
|------|------|
| **Fabric8 > Official Java Client** | 플루언트 DSL, CRD 지원, Mock 테스트, JDK HttpClient 플러그인 (Virtual Thread 호환) |
| **Spring Boot > Quarkus** | 생태계 성숙도, 팀 익숙함, 엔터프라이즈 안정성. 단, 개별 경량 서비스에는 Quarkus 고려 가능 |
| **SSE > WebSocket (Watch)** | K8s Watch는 단방향, HTTP 호환, 자동 재연결. WebSocket은 exec/attach에만 사용 |
| **TanStack Query + Zustand** | 서버 상태와 클라이언트 상태 분리, 2025년 React 생태계 표준 조합 |
| **PostgreSQL > MySQL** | JSONB 타입 지원 우수, 확장성, K8s 메타데이터 저장에 적합 |
| **Tunnel Proxy 방식** | KubeSphere Tower 참고, NAT/방화벽 뒤 클러스터 지원 필수 |
| **Tekton > Jenkins** | K8s 네이티브 CI/CD, CRD 기반 파이프라인, 경량, 클라우드 네이티브 |

---

## 참고 자료

- [KubeSphere Architecture](https://kubesphere.io/docs/v4.1/01-intro/02-architecture/)
- [KubeSphere LuBan Extension Dev Guide](https://dev-guide.kubesphere.io/extension-dev-guide/en/overview/)
- [Headlamp Architecture](https://headlamp.dev/docs/latest/development/architecture/)
- [Fabric8 Kubernetes Client](https://github.com/fabric8io/kubernetes-client)
- [Java Operator SDK (JOSDK)](https://javaoperatorsdk.io/)
- [KubeEdge Architecture](https://kubeedge.io/docs/architecture/)
- [shadcn/ui](https://ui.shadcn.com/)
- [TanStack Query](https://tanstack.com/query/latest)
