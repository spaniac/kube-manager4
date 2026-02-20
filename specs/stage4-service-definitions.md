# Stage 4: Service Definitions

> KubeManager의 11개 마이크로서비스 각각의 책임, 기능 목록, 유스케이스, 도메인 모델, 포트 인터페이스, 이벤트, 서비스 간 의존성을 상세 정의합니다.

---

## 서비스 전체 맵

```
┌─────────────────────────────────────────────────────────────────────┐
│                       km-gateway (API Gateway)                       │
│          JWT 검증, 라우팅, Rate Limiting, SSE/WS 프록시              │
└──┬──────────┬──────────┬──────────┬──────────┬──────────┬───────────┘
   │          │          │          │          │          │
┌──┴───┐ ┌───┴───┐ ┌───┴────┐ ┌───┴───┐ ┌───┴────┐ ┌──┴───────┐
│ AUTH │ │CLUSTER│ │RESOURCE│ │ WORK  │ │MONITOR │ │ LOGGING  │
│      │ │       │ │        │ │ SPACE │ │        │ │          │
└──────┘ └───────┘ └────────┘ └───────┘ └────────┘ └──────────┘
┌──────┐ ┌───────┐ ┌────────┐ ┌─────────────┐
│DEVOPS│ │APP    │ │ EDGE   │ │NOTIFICATION │
│      │ │STORE  │ │        │ │             │
└──────┘ └───────┘ └────────┘ └─────────────┘
```

### 서비스 간 통신 매트릭스

| 호출자 → | AUTH | CLUSTER | RESOURCE | WORKSPACE | MONITOR | LOGGING | DEVOPS | APPSTORE | EDGE | NOTIFICATION |
|-----------|------|---------|----------|-----------|---------|---------|--------|----------|------|-------------|
| **GATEWAY** | REST | - | - | - | - | - | - | - | - | - |
| **AUTH** | - | - | - | REST | - | - | - | - | - | Kafka |
| **CLUSTER** | REST | - | - | - | Kafka | Kafka | - | - | Kafka | Kafka |
| **RESOURCE** | - | REST | - | - | - | - | - | - | - | Kafka |
| **WORKSPACE** | REST | REST | - | - | - | - | - | - | - | Kafka |
| **MONITOR** | - | REST | - | - | - | - | - | - | - | Kafka |
| **DEVOPS** | - | REST | REST | REST | - | - | - | - | - | Kafka |
| **APPSTORE** | - | REST | REST | REST | - | - | - | - | - | Kafka |
| **EDGE** | - | REST | - | - | Kafka | - | - | - | - | Kafka |

- **REST**: 동기 호출 (RestClient)
- **Kafka**: 비동기 이벤트

---

## 1. km-gateway — API Gateway

### 1.1 책임

API Gateway는 외부 요청의 단일 진입점으로, 인증/인가 필터링, 서비스 라우팅, 트래픽 제어를 담당합니다.

### 1.2 기능 목록

| ID | 기능 | 설명 |
|----|------|------|
| GW-01 | JWT 토큰 검증 | 모든 요청에서 JWT Access Token 검증 (화이트리스트 경로 제외) |
| GW-02 | 서비스 라우팅 | URL prefix 기반 대상 서비스 라우팅 |
| GW-03 | Rate Limiting | IP/사용자 기반 요청 횟수 제한 (Redis Token Bucket) |
| GW-04 | 사용자 컨텍스트 전파 | JWT → X-User-Id, X-User-Name, X-User-Roles 헤더 변환 |
| GW-05 | 요청 ID 생성 | X-Request-Id 생성 및 전파 (없으면 ULID 생성) |
| GW-06 | SSE 프록시 | SSE 스트림 요청을 대상 서비스로 프록시 (timeout 없음) |
| GW-07 | WebSocket 프록시 | Pod exec WebSocket 프록시 |
| GW-08 | CORS 처리 | 허용 origin 화이트리스트 기반 CORS |
| GW-09 | 요청/응답 로깅 | 요청 경로, 상태 코드, 지연시간 로깅 |
| GW-10 | Health Check 엔드포인트 | 하위 서비스 헬스 상태 집계 |

### 1.3 라우팅 테이블

```yaml
# 라우팅 규칙 (Spring Cloud Gateway)
routes:
  - id: auth-service
    uri: lb://km-auth
    predicates:
      - Path=/api/v1/auth/**, /api/v1/users/**, /api/v1/roles/**
  - id: cluster-service
    uri: lb://km-cluster
    predicates:
      - Path=/api/v1/clusters/**
  - id: resource-service
    uri: lb://km-resource
    predicates:
      - Path=/api/v1/clusters/*/k8s/**
  - id: workspace-service
    uri: lb://km-workspace
    predicates:
      - Path=/api/v1/workspaces/**
  - id: monitor-service
    uri: lb://km-monitor
    predicates:
      - Path=/api/v1/monitoring/**
  - id: logging-service
    uri: lb://km-logging
    predicates:
      - Path=/api/v1/logging/**, /api/v1/audit-logs/**
  - id: devops-service
    uri: lb://km-devops
    predicates:
      - Path=/api/v1/devops/**
  - id: appstore-service
    uri: lb://km-appstore
    predicates:
      - Path=/api/v1/appstore/**
  - id: edge-service
    uri: lb://km-edge
    predicates:
      - Path=/api/v1/edge/**
  - id: notification-service
    uri: lb://km-notification
    predicates:
      - Path=/api/v1/notifications/**
```

### 1.4 Rate Limiting 정책

| 엔드포인트 | 제한 | 단위 | 키 |
|------------|------|------|-----|
| `POST /api/v1/auth/login` | 5 | 분 | IP |
| `POST /api/v1/auth/token/refresh` | 10 | 분 | 사용자 |
| `GET /api/v1/**` | 200 | 분 | 사용자 |
| `POST/PUT/DELETE /api/v1/**` | 100 | 분 | 사용자 |
| `GET /api/v1/clusters/*/watch/**` | 10 | 분 | 사용자 (SSE 연결) |

### 1.5 JWT 화이트리스트 (인증 불필요 경로)

```
POST /api/v1/auth/login
POST /api/v1/auth/token/refresh
GET  /api/v1/auth/oauth2/**
GET  /actuator/health
GET  /actuator/health/liveness
GET  /actuator/health/readiness
```

---

## 2. km-auth — 인증/인가 서비스

### 2.1 책임

사용자 인증(로그인/로그아웃), JWT 토큰 관리, 플랫폼 RBAC(역할/권한), OAuth2/OIDC 연동, 감사 로그 생성.

### 2.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| AUTH-01 | 로컬 로그인 | username + password 인증, JWT 발급 | P0 |
| AUTH-02 | JWT 토큰 관리 | Access/Refresh Token 발급/갱신/폐기 | P0 |
| AUTH-03 | 사용자 CRUD | 사용자 생성/조회/수정/비활성화 | P0 |
| AUTH-04 | 비밀번호 관리 | 비밀번호 변경, 정책 검증, BCrypt 해싱 | P0 |
| AUTH-05 | 플랫폼 역할 관리 | 역할 CRUD, 권한 정의 | P0 |
| AUTH-06 | 역할 바인딩 | 사용자-역할-스코프 바인딩 관리 | P0 |
| AUTH-07 | OAuth2/OIDC 로그인 | GitHub, Google, Keycloak 등 외부 IdP 연동 | P1 |
| AUTH-08 | LDAP/AD 연동 | 기업 LDAP 디렉토리 연동 인증 | P2 |
| AUTH-09 | 세션 관리 | 활성 세션 조회, 강제 로그아웃 | P1 |
| AUTH-10 | 감사 로그 생성 | 인증/인가 이벤트 감사 로그 발행 | P0 |
| AUTH-11 | API 키 관리 | 서비스 계정용 API 키 생성/폐기 | P2 |

### 2.3 도메인 모델

```java
// 사용자
public record User(
    Long id,
    String username,
    String email,
    String passwordHash,
    UserStatus status,          // ACTIVE, INACTIVE, LOCKED
    String displayName,
    String avatarUrl,
    Instant lastLoginAt,
    Instant createdAt,
    Instant updatedAt
) {}

public enum UserStatus { ACTIVE, INACTIVE, LOCKED }

// 역할
public record Role(
    Long id,
    String name,                // "platform-admin", "cluster-admin"
    RoleScope scope,            // PLATFORM, WORKSPACE, CLUSTER
    String description,
    List<Permission> permissions,
    boolean isBuiltIn           // 기본 제공 역할 여부
) {}

public enum RoleScope { PLATFORM, WORKSPACE, CLUSTER, NAMESPACE }

// 권한
public record Permission(
    String resource,            // "clusters", "users", "workspaces"
    List<String> actions        // ["create", "read", "update", "delete"]
) {}

// 역할 바인딩
public record RoleBinding(
    Long id,
    Long userId,
    Long roleId,
    RoleScope scopeType,
    String scopeRef             // workspace_id, cluster_id 등
) {}
```

### 2.4 유스케이스

```
Port In (인바운드):
├── LoginUseCase                    → 로그인 처리, JWT 발급
├── LogoutUseCase                   → 토큰 폐기, 세션 종료
├── RefreshTokenUseCase             → Access Token 갱신
├── CreateUserUseCase               → 사용자 생성
├── UpdateUserUseCase               → 사용자 정보 수정
├── ChangePasswordUseCase           → 비밀번호 변경
├── GetUserUseCase                  → 사용자 조회
├── ListUsersUseCase                → 사용자 목록 (페이징)
├── ManageRoleUseCase               → 역할 CRUD
├── BindRoleUseCase                 → 역할 바인딩 생성/삭제
├── GetUserPermissionsUseCase       → 특정 사용자의 권한 조회
└── OAuthLoginUseCase               → OAuth2 콜백 처리

Port Out (아웃바운드):
├── UserPersistencePort             → 사용자 DB CRUD
├── RolePersistencePort             → 역할/바인딩 DB CRUD
├── TokenStorePort                  → Redis에 토큰 블랙리스트/세션 저장
├── AuthEventPort                   → 인증 이벤트 발행 (Kafka)
├── OAuthProviderPort               → 외부 OAuth2 Provider 호출
└── AuditLogPort                    → 감사 로그 발행
```

### 2.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `UserLoggedIn` | auth-events | 로그인 성공 |
| `UserLoggedOut` | auth-events | 로그아웃 |
| `UserCreated` | auth-events | 사용자 생성 |
| `UserUpdated` | auth-events | 사용자 수정 |
| `UserDeactivated` | auth-events | 사용자 비활성화 |
| `RoleBindingChanged` | auth-events | 역할 바인딩 변경 |
| `LoginFailed` | auth-events | 로그인 실패 (보안 감사) |

### 2.6 소비 이벤트

| 이벤트 | 소스 | 처리 |
|--------|------|------|
| `WorkspaceDeleted` | km-workspace | 해당 워크스페이스 역할 바인딩 정리 |
| `ClusterDeleted` | km-cluster | 해당 클러스터 역할 바인딩 정리 |

---

## 3. km-cluster — 클러스터 관리 서비스

### 3.1 책임

멀티 클러스터 레지스트리 관리, 클러스터 연결(Direct/Tunnel), 헬스체크, KubernetesClient 풀 라이프사이클 관리.

### 3.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| CLU-01 | 클러스터 등록 | kubeconfig 기반 클러스터 등록 (연결 테스트 포함) | P0 |
| CLU-02 | 클러스터 해제 | 클러스터 제거, KubernetesClient 정리 | P0 |
| CLU-03 | 클러스터 목록/상세 | 등록된 클러스터 목록, 상세 정보 조회 | P0 |
| CLU-04 | 클러스터 수정 | 표시 이름, 라벨, 설명 수정 | P0 |
| CLU-05 | 연결 상태 모니터링 | 주기적 헬스체크 (30초 간격), 상태 변경 이벤트 | P0 |
| CLU-06 | 노드 목록 | 클러스터 노드 목록/상세 조회 | P0 |
| CLU-07 | Direct Connection | kube-apiserver 직접 연결 | P0 |
| CLU-08 | Tunnel Proxy | SSH over HTTP 터널 (NAT/방화벽 뒤 클러스터) | P1 |
| CLU-09 | 클러스터 라벨/태그 | 클러스터 분류를 위한 라벨/태그 관리 | P1 |
| CLU-10 | kubeconfig 갱신 | 만료된 kubeconfig 업데이트 | P1 |
| CLU-11 | 클러스터 버전 정보 | K8s 버전, 컴포넌트 버전 조회 | P0 |
| CLU-12 | 멀티클러스터 집계 | 전체 클러스터 상태 요약 (대시보드용) | P1 |

### 3.3 도메인 모델

```java
public record Cluster(
    Long id,
    String name,
    String displayName,
    ClusterType type,                       // K8S, KUBEEDGE
    ClusterConnectionType connectionType,   // DIRECT, TUNNEL
    String kubeconfigEncrypted,
    String apiServerUrl,
    ClusterStatus status,
    String version,
    int nodeCount,
    Instant lastHeartbeat,
    Map<String, String> labels,
    Map<String, String> metadata,
    Instant createdAt
) {}

public sealed interface ClusterStatus
    permits ClusterStatus.Connected, ClusterStatus.Disconnected,
            ClusterStatus.Degraded, ClusterStatus.Pending {
    record Connected(String version, int nodeCount, Instant since) implements ClusterStatus {}
    record Disconnected(Instant since, String reason) implements ClusterStatus {}
    record Degraded(List<String> unhealthyComponents) implements ClusterStatus {}
    record Pending() implements ClusterStatus {}
}

public enum ClusterType { K8S, KUBEEDGE }
public enum ClusterConnectionType { DIRECT, TUNNEL }

public record Node(
    String name,
    String uid,
    NodeStatus status,
    List<String> roles,          // "master", "worker", "edge"
    String kubeletVersion,
    String osImage,
    String containerRuntime,
    NodeResources allocatable,
    NodeResources capacity,
    Map<String, String> labels,
    Instant createdAt
) {}

public record NodeResources(String cpu, String memory, String pods) {}

public sealed interface NodeStatus
    permits NodeStatus.Ready, NodeStatus.NotReady, NodeStatus.Unknown {
    record Ready() implements NodeStatus {}
    record NotReady(String reason) implements NodeStatus {}
    record Unknown() implements NodeStatus {}
}
```

### 3.4 유스케이스

```
Port In:
├── RegisterClusterUseCase          → 클러스터 등록 (연결 테스트 → 저장 → Client 등록)
├── DeregisterClusterUseCase        → 클러스터 해제 (Client 정리 → 삭제)
├── GetClusterUseCase               → 클러스터 상세 조회
├── ListClustersUseCase             → 클러스터 목록 (페이징, 필터)
├── UpdateClusterUseCase            → 클러스터 메타 수정
├── HealthCheckUseCase              → 수동 헬스체크 트리거
├── ListNodesUseCase                → 노드 목록 조회
├── GetClusterSummaryUseCase        → 멀티클러스터 요약 (대시보드)
└── UpdateKubeconfigUseCase         → kubeconfig 갱신

Port Out:
├── ClusterPersistencePort          → 클러스터 DB CRUD
├── ClusterKubernetesPort           → K8s API 호출 (연결 테스트, 버전 조회, 노드 조회)
├── ClusterClientRegistryPort       → KubernetesClient 레지스트리 관리
├── ClusterEventPort                → 클러스터 이벤트 발행
└── EncryptionPort                  → kubeconfig 암호화/복호화
```

### 3.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `ClusterRegistered` | cluster-events | 클러스터 등록 완료 |
| `ClusterDeregistered` | cluster-events | 클러스터 해제 |
| `ClusterStatusChanged` | cluster-events | 상태 변경 (Connected→Disconnected 등) |
| `ClusterUpdated` | cluster-events | 메타 정보 수정 |

### 3.6 소비 이벤트

없음 (최상위 서비스로, 다른 서비스의 이벤트에 의존하지 않음)

### 3.7 스케줄링

| 작업 | 주기 | 설명 |
|------|------|------|
| 헬스체크 | 30초 | 모든 등록 클러스터 병렬 헬스체크 (Virtual Threads) |
| 연결 복구 | 5분 | Disconnected 클러스터 재연결 시도 |

---

## 4. km-resource — K8s 리소스 관리 서비스

### 4.1 책임

모든 K8s 네이티브 리소스(Pod, Deployment, Service 등) 및 CRD 리소스의 CRUD, YAML 적용/검증, 실시간 Watch(SSE), 권한 기반 UI 액션 제어.

### 4.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| RES-01 | 리소스 목록 | 리소스 종류별 목록 (페이징, labelSelector, fieldSelector) | P0 |
| RES-02 | 리소스 상세 | 개별 리소스 상세 조회 (YAML 포함) | P0 |
| RES-03 | 리소스 생성 | YAML/JSON 기반 리소스 생성 | P0 |
| RES-04 | 리소스 수정 | 리소스 업데이트 (PATCH/PUT) | P0 |
| RES-05 | 리소스 삭제 | 리소스 삭제 (gracePeriod 지원) | P0 |
| RES-06 | YAML 적용 | kubectl apply 동등 기능 (multi-document 지원) | P0 |
| RES-07 | Dry-run 검증 | 서버사이드 dry-run으로 YAML 사전 검증 | P0 |
| RES-08 | 실시간 Watch | SSE 기반 리소스 변경 스트림 | P0 |
| RES-09 | Pod 로그 | Pod 컨테이너 로그 조회/스트리밍 (follow) | P0 |
| RES-10 | Pod Exec | WebSocket 기반 컨테이너 셸 접근 | P0 |
| RES-11 | 이벤트 조회 | K8s Event 목록 (리소스별 필터) | P0 |
| RES-12 | CRD 리소스 관리 | Custom Resource 동적 CRUD | P1 |
| RES-13 | K8s RBAC 체크 | SelfSubjectAccessReview로 사용자 권한 조회 | P0 |
| RES-14 | 네임스페이스 관리 | 네임스페이스 CRUD | P0 |
| RES-15 | 리소스 스케일링 | Deployment/StatefulSet replicas 조정 | P0 |
| RES-16 | 롤링 업데이트/롤백 | Deployment 롤아웃 상태/히스토리/롤백 | P1 |
| RES-17 | 리소스 쿼터 조회 | ResourceQuota / LimitRange 조회 | P1 |

### 4.3 지원 리소스 종류

```
Workloads:      Pod, Deployment, StatefulSet, DaemonSet, Job, CronJob, ReplicaSet
Networking:     Service, Ingress, NetworkPolicy, Endpoints
Storage:        PersistentVolume, PersistentVolumeClaim, StorageClass
Configuration:  ConfigMap, Secret
Access Control: ServiceAccount, Role, ClusterRole, RoleBinding, ClusterRoleBinding
Cluster:        Namespace, Node, Event, ResourceQuota, LimitRange
Custom:         CRD 인스턴스 (동적)
```

### 4.4 도메인 모델

```java
// K8s 리소스를 감싸는 제네릭 도메인 모델
public record K8sResource(
    String apiVersion,
    String kind,
    K8sMetadata metadata,
    Object spec,                // 동적 구조 (JSON)
    Object status               // 동적 구조 (JSON)
) {}

public record K8sMetadata(
    String name,
    String namespace,
    String uid,
    String resourceVersion,
    Map<String, String> labels,
    Map<String, String> annotations,
    Instant creationTimestamp,
    Instant deletionTimestamp
) {}

// Watch 이벤트
public record WatchEvent(
    WatchEventType type,        // ADDED, MODIFIED, DELETED
    K8sResource object,
    String resourceVersion
) {}

public enum WatchEventType { ADDED, MODIFIED, DELETED, ERROR }

// RBAC 체크 결과
public record AccessReviewResult(
    String verb,
    String resource,
    String namespace,
    boolean allowed,
    String reason
) {}
```

### 4.5 유스케이스

```
Port In:
├── ListResourcesUseCase            → 리소스 목록 조회
├── GetResourceUseCase              → 리소스 상세 조회
├── CreateResourceUseCase           → 리소스 생성
├── UpdateResourceUseCase           → 리소스 수정
├── DeleteResourceUseCase           → 리소스 삭제
├── ApplyYamlUseCase                → YAML 적용 (multi-document)
├── DryRunUseCase                   → YAML dry-run 검증
├── WatchResourcesUseCase           → SSE 스트림 Watch
├── GetPodLogsUseCase               → Pod 로그 조회/스트리밍
├── ExecPodUseCase                  → Pod exec WebSocket 핸들링
├── GetEventsUseCase                → K8s Event 조회
├── CheckAccessUseCase              → RBAC 권한 체크 (SelfSubjectAccessReview)
├── ScaleResourceUseCase            → Deployment/StatefulSet 스케일
└── RolloutUseCase                  → 롤아웃 상태/히스토리/롤백

Port Out:
├── KubernetesResourcePort          → Fabric8 K8s API 호출 (리소스 CRUD)
├── KubernetesWatchPort             → SharedIndexInformer 기반 Watch
├── KubernetesExecPort              → Pod exec API 호출
├── KubernetesAuthzPort             → SelfSubjectAccessReview 호출
├── ClusterClientPort               → 클러스터별 KubernetesClient 획득
└── ResourceEventPort               → 리소스 변경 이벤트 발행
```

### 4.6 K8s Impersonation 적용

```
[RULE] 모든 K8s API 호출은 사용자 Impersonation 적용
[RULE] UserContext에서 사용자 정보 추출 → Fabric8 RequestConfig에 설정
[RULE] 플랫폼 관리자도 Impersonation 사용 (cluster-admin이 아닌 실제 사용자 권한)

흐름:
1. Gateway에서 JWT 파싱 → X-User-Name, X-User-Roles 헤더 전파
2. UserContextFilter에서 헤더 → UserContext(ScopedValue) 설정
3. KubernetesResourceAdapter에서 UserContext → RequestConfig(Impersonation) 설정
4. Fabric8 Client가 Impersonation 헤더로 K8s API 호출
5. K8s API Server가 실제 RBAC 적용
```

### 4.7 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `ResourceCreated` | resource-events | 리소스 생성 (감사 로그용) |
| `ResourceUpdated` | resource-events | 리소스 수정 |
| `ResourceDeleted` | resource-events | 리소스 삭제 |
| `ResourceScaled` | resource-events | 스케일링 |
| `YamlApplied` | resource-events | YAML 적용 |

---

## 5. km-workspace — 워크스페이스 서비스

### 5.1 책임

멀티 테넌트 워크스페이스 관리, 워크스페이스-K8s Namespace 매핑, 멤버/역할 관리, 리소스 쿼터 정책.

### 5.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| WKS-01 | 워크스페이스 CRUD | 워크스페이스 생성/조회/수정/삭제 | P0 |
| WKS-02 | 멤버 관리 | 워크스페이스 멤버 초대/제거/역할 변경 | P0 |
| WKS-03 | K8s Namespace 매핑 | 워크스페이스 ↔ K8s Namespace(들) 매핑 | P0 |
| WKS-04 | 리소스 쿼터 | 워크스페이스별 리소스 사용 제한 (CPU, 메모리, Pod 수) | P1 |
| WKS-05 | 워크스페이스 대시보드 | 워크스페이스 리소스 사용 현황 요약 | P1 |
| WKS-06 | 프로젝트 관리 | 워크스페이스 하위 프로젝트 (선택적 계층) | P2 |

### 5.3 도메인 모델

```java
public record Workspace(
    Long id,
    String name,
    String displayName,
    String description,
    Long ownerId,
    List<NamespaceBinding> namespaces,
    WorkspaceQuota quota,
    Instant createdAt
) {}

public record NamespaceBinding(
    String clusterId,
    String namespace
) {}

public record WorkspaceMember(
    Long workspaceId,
    Long userId,
    Long roleId,
    Instant joinedAt
) {}

public record WorkspaceQuota(
    String cpuLimit,        // "10" (cores)
    String memoryLimit,     // "32Gi"
    int podLimit,           // 100
    int namespaceLimit      // 5
) {}
```

### 5.4 유스케이스

```
Port In:
├── CreateWorkspaceUseCase          → 워크스페이스 생성 + K8s Namespace 생성
├── DeleteWorkspaceUseCase          → 워크스페이스 삭제 (Namespace 정리 포함)
├── UpdateWorkspaceUseCase          → 메타 수정
├── ListWorkspacesUseCase           → 워크스페이스 목록 (사용자 권한 기반 필터)
├── GetWorkspaceUseCase             → 워크스페이스 상세
├── InviteMemberUseCase             → 멤버 초대 (역할 지정)
├── RemoveMemberUseCase             → 멤버 제거
├── ChangeMemberRoleUseCase         → 멤버 역할 변경
├── SetQuotaUseCase                 → 리소스 쿼터 설정
└── GetWorkspaceSummaryUseCase      → 리소스 사용 현황

Port Out:
├── WorkspacePersistencePort        → 워크스페이스 DB CRUD
├── MemberPersistencePort           → 멤버 DB CRUD
├── KubernetesNamespacePort         → K8s Namespace 생성/삭제
├── KubernetesQuotaPort             → K8s ResourceQuota 생성/수정
├── AuthServicePort                 → 역할 바인딩 생성 (km-auth 호출)
└── WorkspaceEventPort              → 이벤트 발행
```

### 5.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `WorkspaceCreated` | workspace-events | 워크스페이스 생성 |
| `WorkspaceDeleted` | workspace-events | 워크스페이스 삭제 |
| `MemberInvited` | workspace-events | 멤버 초대 |
| `MemberRemoved` | workspace-events | 멤버 제거 |

---

## 6. km-monitor — 모니터링 서비스

### 6.1 책임

Prometheus API 프록시, 메트릭 쿼리/집계, 커스텀 대시보드 관리, 알림 규칙 관리(Alertmanager 연동).

### 6.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| MON-01 | 메트릭 쿼리 | PromQL 쿼리 실행 (instant/range) | P0 |
| MON-02 | 클러스터 메트릭 | CPU/메모리/네트워크/스토리지 사용률 | P0 |
| MON-03 | 노드 메트릭 | 노드별 리소스 사용률 | P0 |
| MON-04 | 워크로드 메트릭 | Pod/Deployment/StatefulSet 메트릭 | P0 |
| MON-05 | 커스텀 대시보드 | 대시보드 CRUD, 패널 구성 | P1 |
| MON-06 | 기본 대시보드 | 클러스터 개요, 노드 개요 기본 제공 | P0 |
| MON-07 | 알림 규칙 관리 | Alertmanager 규칙 CRUD | P1 |
| MON-08 | 활성 알림 조회 | 현재 발생 중인 알림 목록 | P1 |
| MON-09 | 멀티클러스터 집계 | 여러 클러스터 메트릭 통합 뷰 | P1 |
| MON-10 | 메트릭 프리셋 쿼리 | 자주 사용하는 쿼리 프리셋 제공 | P0 |

### 6.3 도메인 모델

```java
// 대시보드
public record Dashboard(
    Long id,
    String name,
    String description,
    String clusterId,
    List<DashboardPanel> panels,
    DashboardLayout layout,
    Long createdBy,
    boolean isDefault,
    Instant createdAt
) {}

public record DashboardPanel(
    String id,
    String title,
    PanelType type,             // LINE_CHART, AREA_CHART, STAT, TABLE, GAUGE
    String promqlQuery,
    PanelPosition position,
    Map<String, Object> options  // 차트 옵션 (색상, 단위, 임계값 등)
) {}

public record PanelPosition(int x, int y, int width, int height) {}
public enum PanelType { LINE_CHART, AREA_CHART, STAT, TABLE, GAUGE, DONUT }

// 알림 규칙
public record AlertRule(
    Long id,
    String name,
    String clusterId,
    String promqlExpr,
    AlertSeverity severity,
    String duration,            // "5m"
    Long channelId,
    Map<String, String> labels,
    Map<String, String> annotations,
    boolean enabled
) {}

public enum AlertSeverity { CRITICAL, WARNING, INFO }

// 메트릭 쿼리 결과
public record MetricQueryResult(
    String status,
    MetricData data
) {}

public record MetricData(
    String resultType,          // "matrix", "vector", "scalar"
    List<MetricSeries> result
) {}

public record MetricSeries(
    Map<String, String> metric,
    List<MetricValue> values    // [timestamp, value] 쌍
) {}

public record MetricValue(double timestamp, String value) {}
```

### 6.4 유스케이스

```
Port In:
├── QueryMetricsUseCase             → PromQL 즉시/범위 쿼리 실행
├── GetClusterMetricsUseCase        → 클러스터 개요 메트릭 (프리셋)
├── GetNodeMetricsUseCase           → 노드별 메트릭
├── GetWorkloadMetricsUseCase       → 워크로드별 메트릭
├── ManageDashboardUseCase          → 대시보드 CRUD
├── ManageAlertRuleUseCase          → 알림 규칙 CRUD
├── GetActiveAlertsUseCase          → 활성 알림 조회
└── GetMultiClusterSummaryUseCase   → 멀티클러스터 메트릭 집계

Port Out:
├── PrometheusQueryPort             → Prometheus HTTP API 호출
├── AlertmanagerPort                → Alertmanager API 호출
├── DashboardPersistencePort        → 대시보드 DB CRUD
├── AlertRulePersistencePort        → 알림 규칙 DB CRUD
├── ClusterServicePort              → 클러스터 정보 조회 (km-cluster 호출)
└── MonitorEventPort                → 알림 이벤트 발행
```

### 6.5 프리셋 메트릭 쿼리

```yaml
cluster_overview:
  cpu_usage: 'sum(rate(container_cpu_usage_seconds_total{container!=""}[5m])) / sum(machine_cpu_cores) * 100'
  memory_usage: 'sum(container_memory_working_set_bytes{container!=""}) / sum(machine_memory_bytes) * 100'
  pod_count: 'count(kube_pod_info)'
  node_count: 'count(kube_node_info)'
  pod_status: 'sum by (phase) (kube_pod_status_phase)'

node_metrics:
  cpu_usage: 'sum(rate(node_cpu_seconds_total{mode!="idle"}[5m])) by (instance) * 100'
  memory_usage: '(1 - node_memory_MemAvailable_bytes / node_memory_MemTotal_bytes) * 100'
  disk_usage: '(1 - node_filesystem_avail_bytes{mountpoint="/"} / node_filesystem_size_bytes{mountpoint="/"}) * 100'
  network_rx: 'sum(rate(node_network_receive_bytes_total[5m])) by (instance)'
  network_tx: 'sum(rate(node_network_transmit_bytes_total[5m])) by (instance)'

workload_metrics:
  pod_cpu: 'sum(rate(container_cpu_usage_seconds_total{container!="",pod=~"$pod"}[5m])) by (pod)'
  pod_memory: 'sum(container_memory_working_set_bytes{container!="",pod=~"$pod"}) by (pod)'
  pod_restart: 'sum(kube_pod_container_status_restarts_total{pod=~"$pod"}) by (pod)'
```

### 6.6 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `AlertFired` | monitor-alerts | 알림 발생 (→ km-notification) |
| `AlertResolved` | monitor-alerts | 알림 해소 |

---

## 7. km-logging — 로깅 서비스

### 7.1 책임

로그 검색/필터 API, Pod 실시간 로그 스트리밍, 플랫폼 감사 로그 수집/조회.

### 7.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| LOG-01 | 로그 검색 | 키워드 기반 로그 검색 (Elasticsearch/Loki 쿼리) | P0 |
| LOG-02 | 로그 필터링 | 클러스터/네임스페이스/Pod/컨테이너/시간 범위 필터 | P0 |
| LOG-03 | 실시간 로그 스트림 | Pod 로그 follow 모드 (SSE) | P0 |
| LOG-04 | 감사 로그 수집 | Kafka에서 감사 이벤트 소비 → DB 저장 | P0 |
| LOG-05 | 감사 로그 조회 | 감사 로그 검색/필터 (사용자, 시간, 액션 등) | P0 |
| LOG-06 | 로그 다운로드 | 특정 기간 로그를 파일로 다운로드 | P2 |
| LOG-07 | 로그 레벨 히스토그램 | 시간별 로그 레벨 분포 차트 데이터 | P1 |

### 7.3 도메인 모델

```java
// 로그 검색 요청
public record LogSearchRequest(
    String clusterId,
    String namespace,
    String podName,
    String containerName,
    String keyword,
    LogLevel level,
    Instant startTime,
    Instant endTime,
    int limit,
    String sort                 // "asc" | "desc"
) {}

// 로그 항목
public record LogEntry(
    Instant timestamp,
    String namespace,
    String podName,
    String containerName,
    String message,
    LogLevel level,
    Map<String, String> labels
) {}

public enum LogLevel { ERROR, WARN, INFO, DEBUG, TRACE, UNKNOWN }

// 감사 로그
public record AuditLog(
    Long id,
    Long userId,
    String username,
    Long clusterId,
    String action,              // CREATE, UPDATE, DELETE, EXEC, LOGIN, LOGOUT
    String resourceType,
    String resourceName,
    String namespace,
    String requestBody,
    int responseCode,
    String ipAddress,
    Instant createdAt
) {}
```

### 7.4 유스케이스

```
Port In:
├── SearchLogsUseCase               → 로그 검색 (Elasticsearch/Loki)
├── StreamPodLogsUseCase            → Pod 실시간 로그 스트림 (SSE)
├── SearchAuditLogsUseCase          → 감사 로그 검색
├── GetLogHistogramUseCase          → 시간별 로그 레벨 분포
└── DownloadLogsUseCase             → 로그 파일 다운로드

Port Out:
├── LogSearchEnginePort             → Elasticsearch/Loki 쿼리
├── KubernetesPodLogPort            → K8s Pod 로그 API (follow)
├── AuditLogPersistencePort         → 감사 로그 DB CRUD
├── ClusterServicePort              → 클러스터 정보 조회
└── LogEventPort                    → 로그 관련 이벤트 발행
```

### 7.5 소비 이벤트

| 이벤트 | 소스 | 처리 |
|--------|------|------|
| `UserLoggedIn` / `UserLoggedOut` | km-auth | 감사 로그 저장 |
| `LoginFailed` | km-auth | 감사 로그 저장 |
| `ResourceCreated/Updated/Deleted` | km-resource | 감사 로그 저장 |
| `ClusterRegistered/Deregistered` | km-cluster | 감사 로그 저장 |
| `WorkspaceCreated/Deleted` | km-workspace | 감사 로그 저장 |

---

## 8. km-devops — CI/CD 서비스

### 8.1 책임

CI/CD 파이프라인 관리(Tekton CRD), Git 저장소 연동, 빌드 로그 스트리밍, Argo CD 연동(GitOps).

### 8.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| DEV-01 | 파이프라인 CRUD | Tekton Pipeline 리소스 기반 파이프라인 정의 | P0 |
| DEV-02 | 파이프라인 실행 | PipelineRun 생성, 파라미터 지정 | P0 |
| DEV-03 | 실행 로그 스트림 | TaskRun 로그 실시간 스트리밍 (SSE) | P0 |
| DEV-04 | 실행 히스토리 | PipelineRun 목록, 상태, 소요시간 | P0 |
| DEV-05 | Git 저장소 관리 | Git 저장소 연결 (GitHub, GitLab, Bitbucket) | P0 |
| DEV-06 | Git Webhook | Push/PR 이벤트 트리거 파이프라인 실행 | P1 |
| DEV-07 | Argo CD 연동 | Application 조회, 동기화 상태, 수동 Sync | P1 |
| DEV-08 | 이미지 빌드 | Kaniko 기반 Source-to-Image 빌드 태스크 | P1 |
| DEV-09 | 파이프라인 템플릿 | 공통 빌드 파이프라인 템플릿 제공 | P2 |
| DEV-10 | 시크릿 관리 | Git 자격증명, Docker Registry 시크릿 관리 | P0 |

### 8.3 도메인 모델

```java
// 파이프라인 (플랫폼 메타데이터)
public record Pipeline(
    Long id,
    String name,
    Long workspaceId,
    String clusterId,
    String namespace,
    PipelineSource source,
    PipelineType type,          // TEKTON, ARGOCD
    PipelineStatus lastStatus,
    Instant lastRunAt,
    Instant createdAt
) {}

public record PipelineSource(
    String gitRepoUrl,
    String gitBranch,
    String gitCredentialId,
    String pipelineFilePath     // "tekton/pipeline.yaml"
) {}

public enum PipelineType { TEKTON, ARGOCD }
public enum PipelineStatus { IDLE, RUNNING, SUCCEEDED, FAILED, CANCELLED }

// 파이프라인 실행
public record PipelineRun(
    String name,                // PipelineRun K8s 리소스 이름
    String pipelineName,
    PipelineStatus status,
    List<TaskRunStatus> taskRuns,
    Map<String, String> params,
    Instant startedAt,
    Instant completedAt,
    long durationSeconds
) {}

public record TaskRunStatus(
    String name,
    String taskName,
    PipelineStatus status,
    List<StepStatus> steps
) {}

// Git 저장소
public record GitRepository(
    Long id,
    String name,
    String url,
    String provider,            // GITHUB, GITLAB, BITBUCKET
    Long credentialId,
    Long workspaceId
) {}
```

### 8.4 유스케이스

```
Port In:
├── ManagePipelineUseCase           → 파이프라인 CRUD
├── RunPipelineUseCase              → 파이프라인 실행 (PipelineRun 생성)
├── CancelPipelineRunUseCase        → 실행 취소
├── GetPipelineRunsUseCase          → 실행 히스토리 조회
├── StreamRunLogsUseCase            → 실행 로그 스트리밍 (SSE)
├── ManageGitRepositoryUseCase      → Git 저장소 CRUD
├── HandleWebhookUseCase            → Git Webhook 이벤트 처리
├── GetArgoCDAppsUseCase            → Argo CD Application 목록/상태
├── SyncArgoCDAppUseCase            → Argo CD 수동 Sync
└── ManageCredentialUseCase         → Git/Docker 시크릿 관리

Port Out:
├── PipelinePersistencePort         → 파이프라인 메타 DB CRUD
├── KubernetesTektonPort            → Tekton CRD CRUD (Pipeline, PipelineRun, Task)
├── KubernetesLogPort               → TaskRun Pod 로그 스트리밍
├── ArgoCDPort                      → Argo CD API 호출
├── GitProviderPort                 → GitHub/GitLab API 호출
├── SecretManagementPort            → K8s Secret 관리
└── DevopsEventPort                 → 이벤트 발행
```

### 8.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `PipelineRunStarted` | devops-events | 파이프라인 실행 시작 |
| `PipelineRunCompleted` | devops-events | 실행 완료 (성공/실패) |
| `GitWebhookReceived` | devops-events | Git Webhook 수신 |

---

## 9. km-appstore — 앱 스토어 서비스

### 9.1 책임

Helm Chart 레포지토리 관리, 앱 템플릿 카탈로그, 앱 설치/업그레이드/삭제.

### 9.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| APP-01 | 앱 카탈로그 | 설치 가능한 앱(Helm Chart) 목록/검색 | P0 |
| APP-02 | 앱 상세 | Chart README, values, 버전 정보 조회 | P0 |
| APP-03 | 앱 설치 | Helm Release 생성 (values 커스터마이징) | P0 |
| APP-04 | 앱 업그레이드 | 설치된 앱 버전 업그레이드 | P0 |
| APP-05 | 앱 삭제 | Helm Release 삭제 | P0 |
| APP-06 | 설치된 앱 목록 | 클러스터/네임스페이스별 설치된 앱 조회 | P0 |
| APP-07 | Chart 레포 관리 | Helm 레포지토리 등록/삭제/동기화 | P0 |
| APP-08 | 앱 템플릿 업로드 | 커스텀 Chart를 MinIO에 업로드 | P1 |
| APP-09 | 앱 카테고리 관리 | 앱 분류 카테고리 CRUD | P1 |
| APP-10 | values 스키마 렌더링 | Chart values.schema.json 기반 폼 생성 데이터 | P2 |

### 9.3 도메인 모델

```java
// 앱 템플릿 (Helm Chart)
public record AppTemplate(
    Long id,
    String name,
    String displayName,
    String description,
    String chartRepoId,
    String chartName,
    String latestVersion,
    List<String> versions,
    String iconUrl,
    String category,
    String readme,
    Map<String, Object> defaultValues,
    Instant createdAt
) {}

// Helm 릴리스 (설치된 앱)
public record AppRelease(
    String name,                // Helm release name
    String chartName,
    String chartVersion,
    String appVersion,
    String clusterId,
    String namespace,
    ReleaseStatus status,
    Map<String, Object> values,
    int revision,
    Instant installedAt,
    Instant updatedAt
) {}

public enum ReleaseStatus { DEPLOYED, FAILED, PENDING_INSTALL, PENDING_UPGRADE, UNINSTALLING }

// Chart 레포지토리
public record ChartRepository(
    Long id,
    String name,
    String url,
    RepoType type,              // HELM, OCI
    String credential,
    Instant lastSyncAt
) {}

public enum RepoType { HELM, OCI }
```

### 9.4 유스케이스

```
Port In:
├── SearchCatalogUseCase            → 앱 카탈로그 검색
├── GetAppDetailUseCase             → 앱 상세 (README, values)
├── InstallAppUseCase               → 앱 설치 (Helm install)
├── UpgradeAppUseCase               → 앱 업그레이드 (Helm upgrade)
├── UninstallAppUseCase             → 앱 삭제 (Helm uninstall)
├── ListReleasesUseCase             → 설치된 앱 목록
├── ManageChartRepoUseCase          → Chart 레포지토리 CRUD
├── SyncChartRepoUseCase            → 레포지토리 동기화
└── UploadChartUseCase              → 커스텀 Chart 업로드

Port Out:
├── AppTemplatePersistencePort      → 앱 템플릿 DB CRUD
├── ChartRepoPersistencePort        → 레포 DB CRUD
├── HelmClientPort                  → Helm SDK 호출 (install/upgrade/uninstall/list)
├── ChartStoragePort                → MinIO Chart 저장/조회
├── ClusterServicePort              → 클러스터 정보 조회
└── AppstoreEventPort               → 이벤트 발행
```

### 9.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `AppInstalled` | appstore-events | 앱 설치 완료 |
| `AppUpgraded` | appstore-events | 앱 업그레이드 완료 |
| `AppUninstalled` | appstore-events | 앱 삭제 |

---

## 10. km-edge — 엣지 관리 서비스

### 10.1 책임

KubeEdge CloudCore 관리, 엣지 노드 온보딩/상태 모니터링, 엣지 디바이스(DeviceTwin) 관리, CloudStream 터널 관리.

### 10.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| EDG-01 | 엣지 노드 목록 | KubeEdge 엣지 노드 목록/상태 조회 | P0 |
| EDG-02 | 엣지 노드 온보딩 | EdgeCore 설치 명령 생성, 토큰 발급 | P0 |
| EDG-03 | 엣지 노드 상세 | 노드 리소스, 런타임 정보, 연결 상태 | P0 |
| EDG-04 | 엣지 노드 제거 | 노드 드레인 + 삭제 | P0 |
| EDG-05 | 디바이스 목록 | DeviceTwin 기반 IoT 디바이스 목록 | P1 |
| EDG-06 | 디바이스 상세 | 디바이스 속성/상태/트윈 조회 | P1 |
| EDG-07 | 디바이스 모델 관리 | DeviceModel CRD CRUD | P1 |
| EDG-08 | 디바이스 인스턴스 관리 | Device CRD CRUD | P1 |
| EDG-09 | 엣지 앱 배포 | 엣지 노드 대상 워크로드 배포 (nodeSelector) | P1 |
| EDG-10 | CloudStream 상태 | CloudCore-EdgeCore 터널 연결 상태 | P0 |
| EDG-11 | 엣지 메트릭 | EdgeCore 메트릭 수집/조회 (CloudStream 경유) | P2 |
| EDG-12 | 엣지 로그 프록시 | 엣지 Pod 로그 CloudStream 경유 조회 | P2 |

### 10.3 도메인 모델

```java
// 엣지 노드
public record EdgeNode(
    String name,
    String uid,
    EdgeNodeStatus status,
    String edgeCoreVersion,
    String kubeletVersion,
    EdgeNodeSpec spec,
    NodeResources allocatable,
    NodeResources capacity,
    Instant lastHeartbeat,
    Map<String, String> labels
) {}

public sealed interface EdgeNodeStatus
    permits EdgeNodeStatus.Online, EdgeNodeStatus.Offline, EdgeNodeStatus.Unknown {
    record Online(Instant since) implements EdgeNodeStatus {}
    record Offline(Instant since, String reason) implements EdgeNodeStatus {}
    record Unknown() implements EdgeNodeStatus {}
}

public record EdgeNodeSpec(
    String architecture,        // "arm64", "amd64"
    String os,
    String region,
    String location
) {}

// 엣지 디바이스
public record EdgeDevice(
    String name,
    String uid,
    String namespace,
    String deviceModelRef,
    String edgeNodeName,
    DeviceStatus status,
    List<DeviceProperty> properties,
    Map<String, String> labels
) {}

public record DeviceProperty(
    String name,
    String desired,             // 기대 값
    String reported,            // 실제 값
    Instant reportedAt
) {}

public enum DeviceStatus { ONLINE, OFFLINE, UNKNOWN }

// 디바이스 모델
public record DeviceModel(
    String name,
    String namespace,
    List<DeviceModelProperty> properties,
    String protocol             // MQTT, Modbus, Bluetooth, OPC-UA
) {}

public record DeviceModelProperty(
    String name,
    String description,
    PropertyType type,
    AccessMode accessMode
) {}

public enum PropertyType { INT, DOUBLE, STRING, BOOLEAN }
public enum AccessMode { READ_ONLY, READ_WRITE }
```

### 10.4 유스케이스

```
Port In:
├── ListEdgeNodesUseCase            → 엣지 노드 목록
├── GetEdgeNodeDetailUseCase        → 엣지 노드 상세
├── OnboardEdgeNodeUseCase          → 엣지 노드 온보딩 (토큰 생성)
├── RemoveEdgeNodeUseCase           → 엣지 노드 제거
├── ListDevicesUseCase              → 디바이스 목록
├── GetDeviceDetailUseCase          → 디바이스 상세
├── ManageDeviceModelUseCase        → 디바이스 모델 CRUD
├── ManageDeviceUseCase             → 디바이스 인스턴스 CRUD
├── UpdateDevicePropertyUseCase     → 디바이스 속성 변경 (desired)
├── GetCloudStreamStatusUseCase     → CloudStream 연결 상태
└── DeployEdgeAppUseCase            → 엣지 대상 워크로드 배포

Port Out:
├── KubernetesNodePort              → K8s Node API (엣지 노드 조회/삭제)
├── KubeEdgeCRDPort                 → KubeEdge CRD 조회 (Device, DeviceModel)
├── CloudCorePort                   → CloudCore API 호출 (토큰, 상태)
├── ClusterServicePort              → 클러스터 정보 조회
├── EdgePersistencePort             → 엣지 메타 DB
└── EdgeEventPort                   → 이벤트 발행
```

### 10.5 발행 이벤트

| 이벤트 | 토픽 | 설명 |
|--------|------|------|
| `EdgeNodeOnboarded` | edge-events | 엣지 노드 온보딩 |
| `EdgeNodeRemoved` | edge-events | 엣지 노드 제거 |
| `EdgeNodeStatusChanged` | edge-events | 엣지 노드 상태 변경 |
| `DeviceStatusChanged` | edge-events | 디바이스 상태 변경 |

---

## 11. km-notification — 알림 서비스

### 11.1 책임

멀티 채널 알림 발송(이메일, Slack, Webhook, Telegram), 알림 채널 관리, 알림 히스토리, 구독 관리.

### 11.2 기능 목록

| ID | 기능 | 설명 | 우선순위 |
|----|------|------|----------|
| NTF-01 | 알림 채널 관리 | 채널 CRUD (이메일, Slack, Webhook, Telegram) | P0 |
| NTF-02 | 알림 발송 | 이벤트 수신 → 채널별 알림 발송 | P0 |
| NTF-03 | 알림 히스토리 | 발송된 알림 목록/상세 조회 | P0 |
| NTF-04 | 알림 구독 | 사용자별 알림 구독 설정 (이벤트 유형별) | P1 |
| NTF-05 | 알림 템플릿 | 채널별 메시지 템플릿 관리 | P1 |
| NTF-06 | 알림 테스트 | 채널 연결 테스트 발송 | P0 |
| NTF-07 | 알림 뱃지 (인앱) | 프론트엔드 실시간 알림 뱃지 (SSE) | P1 |
| NTF-08 | 알림 무음 | 특정 시간대 알림 무음 설정 | P2 |

### 11.3 도메인 모델

```java
// 알림 채널
public record NotificationChannel(
    Long id,
    String name,
    ChannelType type,
    Map<String, String> config,    // 채널별 설정
    boolean enabled,
    Instant createdAt
) {}

public enum ChannelType { EMAIL, SLACK, WEBHOOK, TELEGRAM }

// 채널별 config 예시
// EMAIL:    { "smtpHost": "...", "smtpPort": "587", "from": "...", "username": "...", "password": "..." }
// SLACK:    { "webhookUrl": "https://hooks.slack.com/..." }
// WEBHOOK:  { "url": "https://...", "headers": "{...}" }
// TELEGRAM: { "botToken": "...", "chatId": "..." }

// 알림 히스토리
public record NotificationHistory(
    Long id,
    Long channelId,
    String channelName,
    ChannelType channelType,
    String eventType,
    String title,
    String message,
    NotificationStatus status,
    String errorMessage,
    Instant sentAt
) {}

public enum NotificationStatus { SENT, FAILED, PENDING }

// 알림 구독
public record NotificationSubscription(
    Long id,
    Long userId,
    String eventPattern,        // "cluster.*", "monitor.alert.*"
    Long channelId,
    boolean enabled
) {}

// 알림 이벤트 (수신)
public record NotificationEvent(
    String eventType,           // "ClusterStatusChanged", "AlertFired"
    String source,              // "km-cluster", "km-monitor"
    String title,
    String message,
    AlertSeverity severity,
    Map<String, String> metadata
) {}
```

### 11.4 유스케이스

```
Port In:
├── ManageChannelUseCase            → 알림 채널 CRUD
├── TestChannelUseCase              → 채널 테스트 발송
├── GetNotificationHistoryUseCase   → 알림 히스토리 조회
├── ManageSubscriptionUseCase       → 구독 설정 CRUD
├── GetUserNotificationsUseCase     → 사용자 알림 목록 (인앱)
├── MarkAsReadUseCase               → 알림 읽음 처리
└── StreamNotificationsUseCase      → SSE 실시간 알림 스트림

Port Out:
├── ChannelPersistencePort          → 채널 DB CRUD
├── HistoryPersistencePort          → 히스토리 DB CRUD
├── SubscriptionPersistencePort     → 구독 DB CRUD
├── EmailSenderPort                 → SMTP 이메일 발송
├── SlackSenderPort                 → Slack Webhook 호출
├── WebhookSenderPort               → HTTP Webhook 호출
├── TelegramSenderPort              → Telegram Bot API 호출
└── InAppNotificationPort           → SSE 채널 관리 (사용자별)
```

### 11.5 소비 이벤트

| 이벤트 | 소스 | 처리 |
|--------|------|------|
| `ClusterStatusChanged` | km-cluster | 클러스터 상태 변경 알림 |
| `AlertFired` / `AlertResolved` | km-monitor | 모니터링 알림 발송 |
| `PipelineRunCompleted` | km-devops | CI/CD 결과 알림 |
| `EdgeNodeStatusChanged` | km-edge | 엣지 노드 상태 알림 |
| `UserCreated` | km-auth | 계정 생성 환영 알림 |
| `ResourceDeleted` (critical) | km-resource | 중요 리소스 삭제 알림 |

---

## 부록: 서비스별 포트 및 DB 격리

| 서비스 | 포트 | DB Schema | Redis Prefix |
|--------|------|-----------|-------------|
| km-gateway | 8080 | - | `gw:` |
| km-auth | 8081 | `km_auth` | `auth:` |
| km-cluster | 8082 | `km_cluster` | `cluster:` |
| km-resource | 8083 | - (K8s API 직접) | `resource:` |
| km-workspace | 8084 | `km_workspace` | `workspace:` |
| km-monitor | 8085 | `km_monitor` | `monitor:` |
| km-logging | 8086 | `km_logging` | `logging:` |
| km-devops | 8087 | `km_devops` | `devops:` |
| km-appstore | 8088 | `km_appstore` | `appstore:` |
| km-edge | 8089 | `km_edge` | `edge:` |
| km-notification | 8090 | `km_notification` | `notification:` |

```
[RULE] 각 서비스는 자체 DB 스키마를 소유 (Schema-per-Service)
[RULE] 서비스 간 DB 직접 접근 금지 (API 통해서만)
[RULE] Redis 키는 서비스 prefix 사용하여 격리
[RULE] Kafka 토픽은 서비스별 고유 토픽 사용
```
