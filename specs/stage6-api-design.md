# Stage 6: API Design

> KubeManager 전체 서비스의 RESTful API 설계를 정의합니다. 각 엔드포인트의 경로, 메서드, 요청/응답 형식, 인증 요구사항, 에러 코드를 포함합니다.

---

## 공통 규칙

### API 기본 컨벤션 (Stage 1 참조)

```
기본 패턴: /api/v1/{resource-plural}

[RULE] 리소스명은 복수형 kebab-case
[RULE] 동사 금지 (REST 원칙) — 예외: 동작형은 POST 사용
[RULE] 중첩 리소스는 2단계까지만 허용
[RULE] 필터/정렬/페이징은 쿼리 파라미터
[RULE] 모든 응답은 ApiResponse<T> 래퍼
[RULE] 인증 필요 엔드포인트는 JWT Bearer Token 필수
```

### 공통 응답 형식

```json
// 성공 응답
{
  "data": { ... },
  "meta": {
    "requestId": "01HZ...",
    "timestamp": "2026-02-20T10:30:00Z"
  }
}

// 에러 응답
{
  "data": {
    "code": "KM-CLU-K001",
    "message": "K8s API 서버에 연결할 수 없습니다.",
    "detail": "Connection refused: https://10.0.0.1:6443",
    "timestamp": "2026-02-20T10:30:00Z",
    "traceId": "abc-123",
    "path": "/api/v1/clusters/prod-01/health-check",
    "validationErrors": null
  },
  "meta": { ... }
}
```

### 공통 쿼리 파라미터

| 파라미터 | 타입 | 기본값 | 설명 |
|----------|------|--------|------|
| `page` | int | 1 | 페이지 번호 (1-based) |
| `size` | int | 20 | 페이지 크기 (max 100) |
| `sort` | string | - | 정렬 `{field},{direction}` (예: `name,asc`) |
| `search` | string | - | 전문 검색어 |

### 공통 응답 헤더

| 헤더 | 설명 |
|------|------|
| `X-Request-Id` | 요청 추적 ID |
| `X-Total-Count` | 목록 API의 전체 항목 수 |

### 인증 표기

| 표기 | 의미 |
|------|------|
| `Public` | 인증 불필요 |
| `Auth` | JWT 인증 필요 |
| `Admin` | 플랫폼 관리자 역할 필요 |
| `ClusterAdmin` | 클러스터 관리자 이상 |
| `WorkspaceAdmin` | 워크스페이스 관리자 이상 |
| `K8s RBAC` | K8s Impersonation으로 권한 위임 |

---

## 1. km-auth API

### 1.1 인증

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `POST` | `/api/v1/auth/login` | Public | 로그인 (JWT 발급) |
| `POST` | `/api/v1/auth/logout` | Auth | 로그아웃 |
| `POST` | `/api/v1/auth/token/refresh` | Public | Access Token 갱신 |
| `GET` | `/api/v1/auth/oauth2/{provider}` | Public | OAuth2 로그인 리다이렉트 |
| `GET` | `/api/v1/auth/oauth2/{provider}/callback` | Public | OAuth2 콜백 |

#### POST /api/v1/auth/login

```yaml
Request:
  body:
    username: string (required)
    password: string (required)

Response 200:
  data:
    accessToken: string
    refreshToken: string
    expiresIn: 3600
    tokenType: "Bearer"
    user:
      id: number
      username: string
      email: string
      displayName: string
      roles: string[]

Error:
  401 KM-AUTH-A001: 잘못된 자격 증명
  401 KM-AUTH-A002: 계정 비활성화
  423 KM-AUTH-A004: 계정 잠금 (로그인 시도 초과)
```

#### POST /api/v1/auth/token/refresh

```yaml
Request:
  body:
    refreshToken: string (required)

Response 200:
  data:
    accessToken: string
    refreshToken: string
    expiresIn: 3600

Error:
  401 KM-AUTH-A003: 리프레시 토큰 만료/무효
```

### 1.2 사용자 관리

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/users` | Admin | 사용자 목록 |
| `POST` | `/api/v1/users` | Admin | 사용자 생성 |
| `GET` | `/api/v1/users/me` | Auth | 현재 사용자 정보 |
| `PUT` | `/api/v1/users/me` | Auth | 내 정보 수정 |
| `PUT` | `/api/v1/users/me/password` | Auth | 비밀번호 변경 |
| `GET` | `/api/v1/users/{userId}` | Admin | 사용자 상세 |
| `PUT` | `/api/v1/users/{userId}` | Admin | 사용자 수정 |
| `DELETE` | `/api/v1/users/{userId}` | Admin | 사용자 비활성화 |
| `GET` | `/api/v1/users/{userId}/permissions` | Auth | 사용자 권한 조회 |

#### GET /api/v1/users

```yaml
Query Parameters:
  page, size, sort, search
  status: string (ACTIVE, INACTIVE, LOCKED)

Response 200:
  data:
    items:
      - id: number
        username: string
        email: string
        displayName: string
        status: string
        roles: string[]
        lastLoginAt: string (ISO 8601)
        createdAt: string
    page: 1
    size: 20
    totalItems: 150
    totalPages: 8
    hasNext: true
    hasPrevious: false
```

#### POST /api/v1/users

```yaml
Request:
  body:
    username: string (required, 3-50자)
    email: string (required, 이메일 형식)
    password: string (required, 정책 충족)
    displayName: string (optional)
    roles:
      - roleId: number
        scopeType: string
        scopeRef: string (optional)

Response 201:
  data:
    id: number
    username: string
    email: string
    displayName: string
    status: "ACTIVE"
    createdAt: string

Error:
  400 KM-AUTH-V001: 비밀번호 정책 미충족
  409 KM-AUTH-C001: 사용자명 중복
  409 KM-AUTH-C002: 이메일 중복
```

### 1.3 역할 관리

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/roles` | Auth | 역할 목록 |
| `POST` | `/api/v1/roles` | Admin | 역할 생성 |
| `GET` | `/api/v1/roles/{roleId}` | Auth | 역할 상세 |
| `PUT` | `/api/v1/roles/{roleId}` | Admin | 역할 수정 |
| `DELETE` | `/api/v1/roles/{roleId}` | Admin | 역할 삭제 |

### 1.4 역할 바인딩

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/role-bindings` | Admin | 역할 바인딩 목록 (필터: userId, scopeType, scopeRef) |
| `POST` | `/api/v1/role-bindings` | Admin | 역할 바인딩 생성 |
| `DELETE` | `/api/v1/role-bindings/{bindingId}` | Admin | 역할 바인딩 삭제 |

#### POST /api/v1/role-bindings

```yaml
Request:
  body:
    userId: number (required)
    roleId: number (required)
    scopeType: string (required, PLATFORM|WORKSPACE|CLUSTER|NAMESPACE)
    scopeRef: string (optional, scopeType이 PLATFORM이면 불필요)

Response 201:
  data:
    id: number
    userId: number
    roleId: number
    scopeType: string
    scopeRef: string
    createdAt: string

Error:
  404 KM-CMN-N001: 사용자/역할 미발견
  409 KM-CMN-C001: 이미 동일 바인딩 존재
```

---

## 2. km-cluster API

### 2.1 클러스터 관리

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters` | Auth | 클러스터 목록 |
| `POST` | `/api/v1/clusters` | Admin | 클러스터 등록 |
| `GET` | `/api/v1/clusters/summary` | Auth | 멀티클러스터 요약 (대시보드) |
| `GET` | `/api/v1/clusters/{clusterId}` | Auth | 클러스터 상세 |
| `PUT` | `/api/v1/clusters/{clusterId}` | ClusterAdmin | 클러스터 수정 |
| `DELETE` | `/api/v1/clusters/{clusterId}` | Admin | 클러스터 해제 |
| `POST` | `/api/v1/clusters/{clusterId}/health-check` | ClusterAdmin | 수동 헬스체크 |
| `PUT` | `/api/v1/clusters/{clusterId}/kubeconfig` | Admin | kubeconfig 갱신 |

#### GET /api/v1/clusters

```yaml
Query Parameters:
  page, size, sort, search
  status: string (CONNECTED, DISCONNECTED, DEGRADED, PENDING)
  type: string (K8S, KUBEEDGE)
  label: string (key=value, 반복 가능)

Response 200:
  data:
    items:
      - id: number
        name: string
        displayName: string
        type: "K8S"
        connectionType: "DIRECT"
        status: "CONNECTED"
        version: "v1.29.2"
        nodeCount: 5
        lastHeartbeatAt: string
        labels: { env: "production", region: "ap-northeast-2" }
        createdAt: string
    page: 1
    size: 20
    totalItems: 3
    totalPages: 1
    hasNext: false
    hasPrevious: false
```

#### POST /api/v1/clusters

```yaml
Request:
  body:
    name: string (required, 3-100자, K8s 네이밍 규칙)
    displayName: string (optional)
    description: string (optional)
    type: string (required, K8S|KUBEEDGE)
    connectionType: string (required, DIRECT|TUNNEL)
    kubeConfig: string (required, kubeconfig YAML)
    labels: object (optional, key-value 쌍)

Response 201:
  data:
    id: number
    name: string
    displayName: string
    type: string
    connectionType: string
    status: "CONNECTED"
    version: "v1.29.2"
    nodeCount: 5
    apiServerUrl: "https://10.0.0.1:6443"
    createdAt: string

Error:
  400 KM-CLU-V001: 잘못된 kubeconfig 형식
  409 KM-CLU-C001: 클러스터 이름 중복
  502 KM-CLU-K001: K8s API 서버 연결 실패
  502 KM-CLU-K002: K8s API 인증 실패
```

### 2.2 노드 조회

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters/{clusterId}/nodes` | Auth | 노드 목록 |
| `GET` | `/api/v1/clusters/{clusterId}/nodes/{nodeName}` | Auth | 노드 상세 |

#### GET /api/v1/clusters/{clusterId}/nodes

```yaml
Query Parameters:
  page, size, sort
  role: string (master, worker, edge)
  status: string (Ready, NotReady)

Response 200:
  data:
    items:
      - name: string
        uid: string
        status: "Ready"
        roles: ["master"]
        kubeletVersion: "v1.29.2"
        osImage: "Ubuntu 22.04"
        containerRuntime: "containerd://1.7.11"
        allocatable:
          cpu: "8"
          memory: "32Gi"
          pods: "110"
        capacity:
          cpu: "8"
          memory: "32Gi"
          pods: "110"
        createdAt: string
    ...
```

---

## 3. km-resource API

### 3.1 K8s 리소스 CRUD

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters/{clusterId}/k8s/namespaces` | K8s RBAC | 네임스페이스 목록 |
| `POST` | `/api/v1/clusters/{clusterId}/k8s/namespaces` | K8s RBAC | 네임스페이스 생성 |
| `GET` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}` | K8s RBAC | 리소스 목록 |
| `POST` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}` | K8s RBAC | 리소스 생성 |
| `GET` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}/{name}` | K8s RBAC | 리소스 상세 |
| `PUT` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}/{name}` | K8s RBAC | 리소스 수정 |
| `PATCH` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}/{name}` | K8s RBAC | 리소스 패치 |
| `DELETE` | `/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/{resource}/{name}` | K8s RBAC | 리소스 삭제 |

#### {resource} 경로 매핑

```
pods, deployments, statefulsets, daemonsets, jobs, cronjobs,
replicasets, services, ingresses, network-policies,
configmaps, secrets, service-accounts,
persistent-volume-claims,
roles, cluster-roles, role-bindings, cluster-role-bindings,
resource-quotas, limit-ranges, events
```

#### 클러스터 스코프 리소스

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters/{clusterId}/k8s/persistent-volumes` | K8s RBAC | PV 목록 |
| `GET` | `/api/v1/clusters/{clusterId}/k8s/storage-classes` | K8s RBAC | StorageClass 목록 |
| `GET` | `/api/v1/clusters/{clusterId}/k8s/cluster-roles` | K8s RBAC | ClusterRole 목록 |

#### GET /api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/deployments

```yaml
Query Parameters:
  page, size, sort
  labelSelector: string (예: app=nginx,tier=frontend)
  fieldSelector: string (예: metadata.name=nginx)

Response 200:
  data:
    items:
      - apiVersion: "apps/v1"
        kind: "Deployment"
        metadata:
          name: "nginx"
          namespace: "default"
          uid: "abc-123"
          resourceVersion: "12345"
          labels: { app: "nginx" }
          annotations: {}
          creationTimestamp: "2026-02-01T00:00:00Z"
        spec:
          replicas: 3
          selector: { matchLabels: { app: "nginx" } }
          template: { ... }
        status:
          replicas: 3
          readyReplicas: 3
          availableReplicas: 3
          conditions: [...]
    page: 1
    size: 20
    totalItems: 12
    totalPages: 1
    hasNext: false
    hasPrevious: false
```

### 3.2 YAML 적용 & 검증

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `POST` | `/api/v1/clusters/{clusterId}/k8s/apply` | K8s RBAC | YAML 적용 (kubectl apply) |
| `POST` | `/api/v1/clusters/{clusterId}/k8s/dry-run` | K8s RBAC | YAML dry-run 검증 |

#### POST /api/v1/clusters/{clusterId}/k8s/apply

```yaml
Request:
  body:
    yaml: string (required, multi-document YAML 지원)
    namespace: string (optional, YAML에 미지정 시 기본 네임스페이스)

Response 200:
  data:
    results:
      - kind: "Deployment"
        name: "nginx"
        namespace: "default"
        action: "created"       # created | configured | unchanged
      - kind: "Service"
        name: "nginx-svc"
        namespace: "default"
        action: "configured"

Error:
  400 KM-RES-V001: 잘못된 YAML 형식
  400 KM-RES-V002: K8s 스키마 검증 실패
  403 KM-RES-P001: K8s RBAC 권한 부족
  409 KM-RES-K004: 리소스 버전 충돌
```

### 3.3 스케일링 & 롤아웃

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `PUT` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/deployments/{name}/scale` | K8s RBAC | 스케일링 |
| `GET` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/deployments/{name}/rollout` | K8s RBAC | 롤아웃 상태 |
| `POST` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/deployments/{name}/rollback` | K8s RBAC | 롤백 |

#### PUT .../deployments/{name}/scale

```yaml
Request:
  body:
    replicas: number (required, 0-1000)

Response 200:
  data:
    name: "nginx"
    namespace: "default"
    desiredReplicas: 5
    currentReplicas: 3
```

### 3.4 Pod 로그 & Exec

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/pods/{name}/logs` | K8s RBAC | Pod 로그 |
| `GET` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/pods/{name}/logs/stream` | K8s RBAC | Pod 로그 SSE 스트림 |
| `WS` | `/api/v1/clusters/{cId}/k8s/namespaces/{ns}/pods/{name}/exec` | K8s RBAC | Pod exec (WebSocket) |

#### GET .../pods/{name}/logs

```yaml
Query Parameters:
  container: string (required if multi-container)
  tailLines: integer (기본: 100)
  sinceSeconds: integer (최근 N초)
  sinceTime: string (ISO 8601)
  timestamps: boolean (기본: false)
  previous: boolean (이전 컨테이너 로그)

Response 200:
  data:
    podName: string
    containerName: string
    logs: string             # 로그 텍스트
```

#### GET .../pods/{name}/logs/stream (SSE)

```yaml
Query Parameters:
  container: string (required if multi-container)
  tailLines: integer (기본: 10, 초기 로드 줄 수)

Response: text/event-stream
  event: log
  data: {"timestamp": "...", "message": "..."}
```

#### WS .../pods/{name}/exec

```yaml
Query Parameters:
  container: string (required if multi-container)
  shell: string (기본: /bin/sh)

WebSocket Messages:
  Client → Server:
    { "type": "stdin", "data": "ls -la\n" }
    { "type": "resize", "cols": 120, "rows": 30 }

  Server → Client:
    { "type": "stdout", "data": "total 42\n..." }
    { "type": "stderr", "data": "error: ..." }
    { "type": "exit", "code": 0 }
```

### 3.5 실시간 Watch (SSE)

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/clusters/{cId}/watch/{resource}` | Auth | 리소스 Watch SSE |

#### GET /api/v1/clusters/{cId}/watch/pods

```yaml
Query Parameters:
  namespace: string (생략 시 전체)
  labelSelector: string
  resourceVersion: string (재연결 시 마지막 버전부터)

Response: text/event-stream
  event: ADDED
  id: 12345                  # resourceVersion
  data: { "metadata": { "name": "nginx-abc", ... }, "spec": {...}, "status": {...} }

  event: MODIFIED
  id: 12346
  data: { ... }

  event: DELETED
  id: 12347
  data: { ... }
```

### 3.6 RBAC 체크

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `POST` | `/api/v1/clusters/{cId}/k8s/access-review` | Auth | K8s 권한 체크 |

#### POST .../access-review

```yaml
Request:
  body:
    checks:
      - verb: "create"
        resource: "deployments"
        group: "apps"
        namespace: "default"
      - verb: "delete"
        resource: "pods"
        namespace: "default"

Response 200:
  data:
    results:
      - verb: "create"
        resource: "deployments"
        namespace: "default"
        allowed: true
      - verb: "delete"
        resource: "pods"
        namespace: "default"
        allowed: false
        reason: "RBAC: access denied"
```

---

## 4. km-workspace API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/workspaces` | Auth | 워크스페이스 목록 (내 권한 범위) |
| `POST` | `/api/v1/workspaces` | Admin | 워크스페이스 생성 |
| `GET` | `/api/v1/workspaces/{wsId}` | Auth | 워크스페이스 상세 |
| `PUT` | `/api/v1/workspaces/{wsId}` | WorkspaceAdmin | 수정 |
| `DELETE` | `/api/v1/workspaces/{wsId}` | Admin | 삭제 |
| `GET` | `/api/v1/workspaces/{wsId}/members` | Auth | 멤버 목록 |
| `POST` | `/api/v1/workspaces/{wsId}/members` | WorkspaceAdmin | 멤버 초대 |
| `PUT` | `/api/v1/workspaces/{wsId}/members/{userId}` | WorkspaceAdmin | 멤버 역할 변경 |
| `DELETE` | `/api/v1/workspaces/{wsId}/members/{userId}` | WorkspaceAdmin | 멤버 제거 |
| `GET` | `/api/v1/workspaces/{wsId}/namespaces` | Auth | 네임스페이스 바인딩 목록 |
| `POST` | `/api/v1/workspaces/{wsId}/namespaces` | WorkspaceAdmin | 네임스페이스 바인딩 추가 |
| `DELETE` | `/api/v1/workspaces/{wsId}/namespaces/{bindingId}` | WorkspaceAdmin | 바인딩 해제 |
| `GET` | `/api/v1/workspaces/{wsId}/quotas` | Auth | 쿼터 조회 |
| `PUT` | `/api/v1/workspaces/{wsId}/quotas` | Admin | 쿼터 설정 |
| `GET` | `/api/v1/workspaces/{wsId}/summary` | Auth | 리소스 사용 현황 |

#### POST /api/v1/workspaces

```yaml
Request:
  body:
    name: string (required)
    displayName: string (optional)
    description: string (optional)

Response 201:
  data:
    id: number
    name: string
    displayName: string
    description: string
    ownerId: number
    status: "ACTIVE"
    createdAt: string
```

#### POST /api/v1/workspaces/{wsId}/members

```yaml
Request:
  body:
    userId: number (required)
    roleId: number (required)

Response 201:
  data:
    workspaceId: number
    userId: number
    username: string
    roleId: number
    roleName: string
    joinedAt: string
```

---

## 5. km-monitor API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `POST` | `/api/v1/monitoring/query` | Auth | PromQL 즉시 쿼리 |
| `POST` | `/api/v1/monitoring/query-range` | Auth | PromQL 범위 쿼리 |
| `GET` | `/api/v1/monitoring/clusters/{cId}/overview` | Auth | 클러스터 메트릭 개요 |
| `GET` | `/api/v1/monitoring/clusters/{cId}/nodes/{nodeName}/metrics` | Auth | 노드 메트릭 |
| `GET` | `/api/v1/monitoring/presets` | Auth | 프리셋 쿼리 목록 |
| `GET` | `/api/v1/monitoring/dashboards` | Auth | 대시보드 목록 |
| `POST` | `/api/v1/monitoring/dashboards` | Auth | 대시보드 생성 |
| `GET` | `/api/v1/monitoring/dashboards/{dashId}` | Auth | 대시보드 상세 |
| `PUT` | `/api/v1/monitoring/dashboards/{dashId}` | Auth | 대시보드 수정 |
| `DELETE` | `/api/v1/monitoring/dashboards/{dashId}` | Auth | 대시보드 삭제 |
| `GET` | `/api/v1/monitoring/alert-rules` | Auth | 알림 규칙 목록 |
| `POST` | `/api/v1/monitoring/alert-rules` | ClusterAdmin | 알림 규칙 생성 |
| `PUT` | `/api/v1/monitoring/alert-rules/{ruleId}` | ClusterAdmin | 알림 규칙 수정 |
| `DELETE` | `/api/v1/monitoring/alert-rules/{ruleId}` | ClusterAdmin | 알림 규칙 삭제 |
| `GET` | `/api/v1/monitoring/alerts` | Auth | 활성 알림 목록 |

#### POST /api/v1/monitoring/query-range

```yaml
Request:
  body:
    clusterId: string (required)
    query: string (required, PromQL)
    start: string (required, ISO 8601)
    end: string (required, ISO 8601)
    step: string (required, "15s", "1m", "5m")

Response 200:
  data:
    resultType: "matrix"
    result:
      - metric: { instance: "node-01", job: "node-exporter" }
        values:
          - [1708416000, "45.2"]
          - [1708416060, "47.8"]
          - [1708416120, "44.1"]
```

#### GET /api/v1/monitoring/clusters/{cId}/overview

```yaml
Response 200:
  data:
    clusterId: string
    clusterName: string
    metrics:
      cpuUsagePercent: 45.2
      memoryUsagePercent: 67.8
      podCount: 120
      nodeCount: 5
      podStatusDistribution:
        Running: 110
        Pending: 5
        Failed: 3
        Succeeded: 2
      nodeStatusDistribution:
        Ready: 4
        NotReady: 1
    timestamp: string
```

---

## 6. km-logging API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `POST` | `/api/v1/logging/search` | Auth | 로그 검색 |
| `GET` | `/api/v1/logging/histogram` | Auth | 로그 레벨 히스토그램 |
| `GET` | `/api/v1/audit-logs` | Admin | 감사 로그 검색 |
| `GET` | `/api/v1/audit-logs/{logId}` | Admin | 감사 로그 상세 |

#### POST /api/v1/logging/search

```yaml
Request:
  body:
    clusterId: string (required)
    namespace: string (optional)
    podName: string (optional)
    containerName: string (optional)
    keyword: string (optional)
    level: string (optional, ERROR|WARN|INFO|DEBUG)
    startTime: string (required, ISO 8601)
    endTime: string (required, ISO 8601)
    limit: integer (기본: 100, max: 1000)
    sort: string (기본: "desc")

Response 200:
  data:
    items:
      - timestamp: "2026-02-20T10:30:00.123Z"
        namespace: "default"
        podName: "nginx-abc"
        containerName: "nginx"
        message: "GET /api/health 200 3ms"
        level: "INFO"
        labels: { app: "nginx" }
    totalHits: 1500
    hasMore: true
```

#### GET /api/v1/audit-logs

```yaml
Query Parameters:
  page, size, sort
  userId: number
  username: string
  clusterId: number
  action: string (CREATE, UPDATE, DELETE, EXEC, LOGIN, LOGOUT)
  resourceType: string
  startTime: string (ISO 8601)
  endTime: string (ISO 8601)

Response 200:
  data:
    items:
      - id: number
        userId: number
        username: "admin"
        clusterId: number
        clusterName: "production"
        action: "DELETE"
        resourceType: "Deployment"
        resourceName: "nginx"
        namespace: "default"
        responseCode: 200
        ipAddress: "10.0.0.1"
        traceId: "abc-123"
        createdAt: string
    ...
```

---

## 7. km-devops API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/devops/pipelines` | Auth | 파이프라인 목록 |
| `POST` | `/api/v1/devops/pipelines` | WorkspaceAdmin | 파이프라인 생성 |
| `GET` | `/api/v1/devops/pipelines/{pId}` | Auth | 파이프라인 상세 |
| `PUT` | `/api/v1/devops/pipelines/{pId}` | WorkspaceAdmin | 수정 |
| `DELETE` | `/api/v1/devops/pipelines/{pId}` | WorkspaceAdmin | 삭제 |
| `POST` | `/api/v1/devops/pipelines/{pId}/runs` | Auth | 파이프라인 실행 |
| `GET` | `/api/v1/devops/pipelines/{pId}/runs` | Auth | 실행 히스토리 |
| `GET` | `/api/v1/devops/pipelines/{pId}/runs/{runId}` | Auth | 실행 상세 |
| `POST` | `/api/v1/devops/pipelines/{pId}/runs/{runId}/cancel` | Auth | 실행 취소 |
| `GET` | `/api/v1/devops/pipelines/{pId}/runs/{runId}/logs` | Auth | 실행 로그 SSE 스트림 |
| `GET` | `/api/v1/devops/git-repositories` | Auth | Git 저장소 목록 |
| `POST` | `/api/v1/devops/git-repositories` | WorkspaceAdmin | Git 저장소 등록 |
| `DELETE` | `/api/v1/devops/git-repositories/{repoId}` | WorkspaceAdmin | 저장소 삭제 |
| `POST` | `/api/v1/devops/webhooks/{provider}` | Public | Git Webhook 수신 |
| `GET` | `/api/v1/devops/argocd/applications` | Auth | Argo CD 앱 목록 |
| `POST` | `/api/v1/devops/argocd/applications/{appName}/sync` | Auth | Argo CD 수동 Sync |

#### POST /api/v1/devops/pipelines/{pId}/runs

```yaml
Request:
  body:
    params:                         # 파이프라인 파라미터 오버라이드
      IMAGE_TAG: "v1.2.3"
      DEPLOY_ENV: "staging"

Response 201:
  data:
    id: number
    runName: "pipeline-abc-run-5"
    pipelineName: string
    status: "RUNNING"
    params: { IMAGE_TAG: "v1.2.3", DEPLOY_ENV: "staging" }
    startedAt: string
```

#### GET .../runs/{runId}/logs (SSE)

```yaml
Query Parameters:
  taskName: string (optional, 특정 태스크만)
  follow: boolean (기본: true)

Response: text/event-stream
  event: log
  data: {"taskName": "build", "step": "clone", "timestamp": "...", "message": "Cloning repository..."}

  event: status
  data: {"taskName": "build", "status": "SUCCEEDED"}

  event: completed
  data: {"status": "SUCCEEDED", "durationSeconds": 120}
```

---

## 8. km-appstore API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/appstore/catalog` | Auth | 앱 카탈로그 검색 |
| `GET` | `/api/v1/appstore/catalog/{appId}` | Auth | 앱 상세 |
| `GET` | `/api/v1/appstore/catalog/{appId}/versions` | Auth | 앱 버전 목록 |
| `GET` | `/api/v1/appstore/catalog/{appId}/versions/{ver}` | Auth | 특정 버전 상세 (README, values) |
| `GET` | `/api/v1/appstore/categories` | Auth | 카테고리 목록 |
| `GET` | `/api/v1/appstore/releases` | Auth | 설치된 앱 목록 |
| `POST` | `/api/v1/appstore/releases` | Auth | 앱 설치 |
| `PUT` | `/api/v1/appstore/releases/{relName}` | Auth | 앱 업그레이드 |
| `DELETE` | `/api/v1/appstore/releases/{relName}` | Auth | 앱 삭제 |
| `GET` | `/api/v1/appstore/releases/{relName}` | Auth | 설치된 앱 상세 |
| `GET` | `/api/v1/appstore/repositories` | Admin | Chart 레포 목록 |
| `POST` | `/api/v1/appstore/repositories` | Admin | Chart 레포 등록 |
| `DELETE` | `/api/v1/appstore/repositories/{repoId}` | Admin | Chart 레포 삭제 |
| `POST` | `/api/v1/appstore/repositories/{repoId}/sync` | Admin | 레포 동기화 |

#### GET /api/v1/appstore/catalog

```yaml
Query Parameters:
  page, size, sort, search
  category: string
  repoId: number

Response 200:
  data:
    items:
      - id: number
        chartName: "postgresql"
        displayName: "PostgreSQL"
        description: "PostgreSQL object-relational database"
        iconUrl: "https://..."
        category: "database"
        latestVersion: "15.5.0"
        repoName: "bitnami"
    ...
```

#### POST /api/v1/appstore/releases

```yaml
Request:
  body:
    chartName: string (required)
    chartVersion: string (required)
    releaseName: string (required, Helm release name)
    clusterId: string (required)
    namespace: string (required)
    values: object (optional, values 오버라이드)

Response 201:
  data:
    releaseName: "my-postgres"
    chartName: "postgresql"
    chartVersion: "15.5.0"
    clusterId: string
    namespace: "default"
    status: "DEPLOYED"
    revision: 1
    notes: "PostgreSQL can be accessed via port 5432..."
    installedAt: string
```

---

## 9. km-edge API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/edge/nodes` | Auth | 엣지 노드 목록 |
| `GET` | `/api/v1/edge/nodes/{nodeName}` | Auth | 엣지 노드 상세 |
| `POST` | `/api/v1/edge/nodes/onboard` | ClusterAdmin | 온보딩 토큰 생성 |
| `DELETE` | `/api/v1/edge/nodes/{nodeName}` | ClusterAdmin | 엣지 노드 제거 |
| `GET` | `/api/v1/edge/cloudstream/status` | Auth | CloudStream 연결 상태 |
| `GET` | `/api/v1/edge/devices` | Auth | 디바이스 목록 |
| `GET` | `/api/v1/edge/devices/{deviceName}` | Auth | 디바이스 상세 |
| `POST` | `/api/v1/edge/devices` | Auth | 디바이스 생성 (Device CRD) |
| `PUT` | `/api/v1/edge/devices/{deviceName}` | Auth | 디바이스 수정 |
| `DELETE` | `/api/v1/edge/devices/{deviceName}` | Auth | 디바이스 삭제 |
| `PUT` | `/api/v1/edge/devices/{deviceName}/desired` | Auth | 디바이스 속성 변경 |
| `GET` | `/api/v1/edge/device-models` | Auth | 디바이스 모델 목록 |
| `POST` | `/api/v1/edge/device-models` | Auth | 디바이스 모델 생성 |
| `PUT` | `/api/v1/edge/device-models/{modelName}` | Auth | 모델 수정 |
| `DELETE` | `/api/v1/edge/device-models/{modelName}` | Auth | 모델 삭제 |

#### POST /api/v1/edge/nodes/onboard

```yaml
Request:
  body:
    clusterId: string (required)
    nodeName: string (optional, 자동 생성 가능)
    region: string (optional)
    location: string (optional)
    labels: object (optional)

Response 201:
  data:
    token: string                # EdgeCore 등록 토큰
    expiresAt: string
    cloudCoreAddress: "10.0.0.1:10000"
    installCommand: "keadm join --cloudcore-ipport=10.0.0.1:10000 --token=..."
    nodeName: string
```

#### GET /api/v1/edge/devices/{deviceName}

```yaml
Query Parameters:
  clusterId: string (required)
  namespace: string (required)

Response 200:
  data:
    name: "temperature-sensor-01"
    namespace: "edge-devices"
    deviceModelRef: "temperature-sensor-model"
    edgeNodeName: "edge-node-01"
    status: "ONLINE"
    properties:
      - name: "temperature"
        desired: "25.0"
        reported: "24.8"
        reportedAt: "2026-02-20T10:30:00Z"
      - name: "humidity"
        desired: null
        reported: "65.2"
        reportedAt: "2026-02-20T10:30:00Z"
    labels: { location: "building-a", floor: "3" }
```

---

## 10. km-notification API

| Method | Path | Auth | 설명 |
|--------|------|------|------|
| `GET` | `/api/v1/notifications/channels` | Admin | 알림 채널 목록 |
| `POST` | `/api/v1/notifications/channels` | Admin | 채널 생성 |
| `PUT` | `/api/v1/notifications/channels/{chId}` | Admin | 채널 수정 |
| `DELETE` | `/api/v1/notifications/channels/{chId}` | Admin | 채널 삭제 |
| `POST` | `/api/v1/notifications/channels/{chId}/test` | Admin | 채널 테스트 |
| `GET` | `/api/v1/notifications/subscriptions` | Auth | 내 구독 목록 |
| `POST` | `/api/v1/notifications/subscriptions` | Auth | 구독 생성 |
| `PUT` | `/api/v1/notifications/subscriptions/{subId}` | Auth | 구독 수정 |
| `DELETE` | `/api/v1/notifications/subscriptions/{subId}` | Auth | 구독 삭제 |
| `GET` | `/api/v1/notifications/history` | Admin | 발송 이력 |
| `GET` | `/api/v1/notifications/me` | Auth | 내 알림 목록 (인앱) |
| `PUT` | `/api/v1/notifications/me/{notifId}/read` | Auth | 알림 읽음 처리 |
| `PUT` | `/api/v1/notifications/me/read-all` | Auth | 전체 읽음 처리 |
| `GET` | `/api/v1/notifications/me/unread-count` | Auth | 읽지 않은 알림 수 |
| `GET` | `/api/v1/notifications/me/stream` | Auth | 실시간 알림 SSE |

#### POST /api/v1/notifications/channels

```yaml
Request:
  body:
    name: string (required)
    channelType: string (required, EMAIL|SLACK|WEBHOOK|TELEGRAM)
    config:
      # EMAIL
      smtpHost: string
      smtpPort: number
      from: string
      username: string
      password: string
      # SLACK
      webhookUrl: string
      # WEBHOOK
      url: string
      headers: object
      # TELEGRAM
      botToken: string
      chatId: string

Response 201:
  data:
    id: number
    name: string
    channelType: string
    isEnabled: true
    isVerified: false
    createdAt: string
```

#### GET /api/v1/notifications/me/stream (SSE)

```yaml
Response: text/event-stream
  event: notification
  data: {
    "id": 123,
    "title": "클러스터 연결 끊김",
    "message": "production 클러스터의 연결이 끊겼습니다.",
    "severity": "CRITICAL",
    "eventType": "ClusterStatusChanged",
    "link": "/clusters/prod-01",
    "createdAt": "2026-02-20T10:30:00Z"
  }

  event: badge
  data: { "unreadCount": 5 }
```

---

## 부록: API 버전 관리 전략

```
[RULE] API 버전은 URL 경로에 포함: /api/v1/...
[RULE] Breaking change 시 v2 도입, v1 최소 6개월 유지
[RULE] Minor change는 기존 버전에 하위 호환 추가
[RULE] Deprecated 엔드포인트는 Warning 헤더로 고지

Breaking Change 기준:
- 필수 파라미터 추가
- 응답 필드 제거/이름 변경
- 상태 코드 변경
- 의미론적 변경

Non-Breaking Change:
- 선택적 파라미터 추가
- 응답 필드 추가
- 새 엔드포인트 추가
- 에러 코드 추가
```

## 부록: SpringDoc OpenAPI 설정

```java
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI kubeManagerOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("KubeManager API")
                .version("v1")
                .description("KubeManager K8s/KubeEdge 관리 플랫폼 API"))
            .addSecurityItem(new SecurityRequirement().addList("Bearer"))
            .components(new Components()
                .addSecuritySchemes("Bearer",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}

// 각 서비스 Controller에서 @Tag, @Operation 어노테이션 사용
@Tag(name = "Clusters", description = "클러스터 관리 API")
@RestController
@RequestMapping("/api/v1/clusters")
public class ClusterController {

    @Operation(summary = "클러스터 목록", description = "등록된 클러스터 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    @GetMapping
    public ApiResponse<PageResponse<ClusterResponse>> listClusters(...) { ... }
}
```
