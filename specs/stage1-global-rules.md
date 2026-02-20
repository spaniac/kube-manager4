# Stage 1: Global Rules & Conventions

> KubeManager 프로젝트 전체에 적용되는 글로벌 규칙과 컨벤션을 정의합니다.

---

## 1. 코딩 컨벤션

### 1.1 Java (Backend)

#### 기본 규칙
- **Java 버전**: 21 LTS
- **스타일 가이드**: Google Java Style Guide 기반 (커스터마이징 포함)
- **포매터**: `google-java-format` (IntelliJ/VS Code 플러그인)
- **린터**: Checkstyle + SpotBugs
- **들여쓰기**: 4 spaces (탭 금지)
- **최대 줄 길이**: 120자
- **파일 인코딩**: UTF-8

#### 네이밍 컨벤션

| 대상 | 규칙 | 예시 |
|------|------|------|
| 패키지 | lowercase, dot-separated | `com.kubemanager.cluster.adapter.in.rest` |
| 클래스 | PascalCase | `ClusterRegistryService` |
| 인터페이스 | PascalCase (I 접두사 금지) | `ClusterRepository` |
| 메서드 | camelCase, 동사로 시작 | `findClusterById()`, `registerCluster()` |
| 변수 | camelCase | `clusterName`, `nodeCount` |
| 상수 | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT`, `DEFAULT_NAMESPACE` |
| Enum 값 | UPPER_SNAKE_CASE | `CONNECTED`, `DISCONNECTED` |
| 제네릭 타입 | 단일 대문자 또는 의미있는 이름 | `<T>`, `<E extends Resource>` |

#### Java 21+ 활용 규칙
```java
// [REQUIRED] Record를 DTO/값 객체에 적극 사용
public record ClusterInfo(String id, String name, ClusterState state) {}

// [REQUIRED] Sealed interface로 상태/이벤트 모델링
public sealed interface ClusterState permits Connected, Disconnected, Degraded {}

// [REQUIRED] Pattern matching switch 사용
return switch (state) {
    case Connected c -> "Online: " + c.version();
    case Disconnected d -> "Offline since " + d.since();
    case Degraded g -> "Degraded: " + g.reason();
};

// [REQUIRED] Virtual Thread 사용 시 synchronized 대신 ReentrantLock
private final ReentrantLock lock = new ReentrantLock();

// [PREFERRED] var 사용은 타입이 명확한 경우에만
var clusters = clusterRepository.findAll(); // OK - 타입 추론 명확
var result = process(data); // AVOID - 타입 불명확
```

#### Import 규칙
```java
// 순서: java → javax → org → com → static imports
// 와일드카드 임포트 금지 (*, static * 모두)
import java.util.List;
import java.util.Map;
// 빈 줄
import org.springframework.stereotype.Service;
// 빈 줄
import com.kubemanager.cluster.domain.model.Cluster;
```

#### 주석 규칙
```java
// [REQUIRED] 모든 public API에 Javadoc
/**
 * 클러스터를 레지스트리에 등록합니다.
 *
 * @param request 클러스터 등록 요청 정보
 * @return 등록된 클러스터 정보
 * @throws ClusterAlreadyExistsException 동일 이름의 클러스터가 이미 존재할 경우
 */
public ClusterInfo registerCluster(RegisterClusterRequest request);

// [AVOID] 자명한 코드에 불필요한 주석 금지
// 나쁜 예: int count = list.size(); // 리스트 사이즈를 가져온다

// [PREFERRED] 복잡한 비즈니스 로직에는 "왜(why)" 설명
// K8s API는 resourceVersion 불일치 시 409를 반환하므로 재시도 필요
```

### 1.2 TypeScript (Frontend)

#### 기본 규칙
- **TypeScript 버전**: 5.x (strict mode 필수)
- **스타일 가이드**: ESLint + Prettier
- **들여쓰기**: 2 spaces
- **최대 줄 길이**: 100자
- **세미콜론**: 사용
- **따옴표**: 싱글 쿼트 (`'`)
- **trailing comma**: always

#### 네이밍 컨벤션

| 대상 | 규칙 | 예시 |
|------|------|------|
| 파일 (컴포넌트) | PascalCase | `ClusterList.tsx`, `PodDetail.tsx` |
| 파일 (유틸/훅) | camelCase | `useK8sWatch.ts`, `formatResource.ts` |
| 파일 (상수/타입) | camelCase | `clusterTypes.ts`, `apiEndpoints.ts` |
| 컴포넌트 | PascalCase | `ClusterCard`, `ResourceTable` |
| 훅 | camelCase, use 접두사 | `useClusterList`, `useK8sWatch` |
| 함수 | camelCase | `fetchPods`, `formatMemory` |
| 변수 | camelCase | `clusterName`, `isLoading` |
| 상수 | UPPER_SNAKE_CASE | `API_BASE_URL`, `MAX_LOG_LINES` |
| 타입/인터페이스 | PascalCase | `ClusterInfo`, `PodListResponse` |
| Enum | PascalCase (값도 PascalCase) | `ClusterStatus.Connected` |
| CSS 변수 | kebab-case | `--color-primary`, `--spacing-md` |

#### TypeScript 규칙
```typescript
// [REQUIRED] interface보다 type 선호 (union, intersection 활용도)
type ClusterState = 'connected' | 'disconnected' | 'degraded';

type ClusterInfo = {
  id: string;
  name: string;
  state: ClusterState;
  nodeCount: number;
};

// [REQUIRED] 함수 반환 타입 명시 (public API)
function formatBytes(bytes: number): string {
  // ...
}

// [REQUIRED] 컴포넌트 Props 타입은 ComponentNameProps 패턴
type ClusterCardProps = {
  cluster: ClusterInfo;
  onSelect: (id: string) => void;
  isActive?: boolean;
};

export function ClusterCard({ cluster, onSelect, isActive = false }: ClusterCardProps) {
  // ...
}

// [AVOID] any 타입 사용 금지. 불가피한 경우 unknown 사용
// [AVOID] non-null assertion (!) 사용 최소화
// [PREFERRED] optional chaining (?.) 과 nullish coalescing (??) 사용
const name = cluster?.metadata?.name ?? 'unknown';

// [REQUIRED] 비동기 에러 처리 필수
try {
  const data = await fetchClusters();
} catch (error) {
  if (error instanceof ApiError) {
    // 타입 좁힘으로 처리
  }
}
```

#### React 컴포넌트 규칙
```typescript
// [REQUIRED] 함수 선언식 사용 (arrow function 대신)
// 이유: Fast Refresh 호환, DevTools 디스플레이 이름 자동 설정
export function ClusterList({ filters }: ClusterListProps) {
  // ...
}

// [AVOID] default export 금지 (named export만 사용)
// 이유: 리팩토링 안전성, 자동 import 정확도
export { ClusterList };

// [REQUIRED] 커스텀 훅으로 로직 분리
// 컴포넌트는 렌더링에 집중, 데이터 페칭/상태 로직은 훅으로
export function useClusterList(filters: ClusterFilters) {
  return useQuery({
    queryKey: ['clusters', filters],
    queryFn: () => clusterApi.list(filters),
  });
}
```

---

## 2. 네이밍 규칙 통합

### 2.1 프로젝트 네이밍

| 대상 | 규칙 | 예시 |
|------|------|------|
| 서비스명 | `km-{domain}` | `km-auth`, `km-cluster`, `km-resource` |
| Gradle group | `com.kubemanager` | |
| Gradle module name | `km-{domain}` | `km-common`, `km-cluster` |
| Docker 이미지 | `kubemanager/{service}` | `kubemanager/km-auth:1.0.0` |
| Helm 차트 | `kubemanager` | |
| K8s namespace | `kubemanager-system` | |
| ConfigMap/Secret | `km-{service}-config` | `km-auth-config` |

### 2.2 Java 패키지 구조

```
com.kubemanager.{service}.{layer}.{sublayer}

예시:
com.kubemanager.cluster.adapter.in.rest        # REST 컨트롤러
com.kubemanager.cluster.adapter.out.kubernetes  # K8s 클라이언트 어댑터
com.kubemanager.cluster.adapter.out.persistence # JPA 레포지토리
com.kubemanager.cluster.application.port.in     # 인바운드 포트 (유스케이스 인터페이스)
com.kubemanager.cluster.application.port.out    # 아웃바운드 포트 (레포지토리 인터페이스)
com.kubemanager.cluster.application.service     # 유스케이스 구현체
com.kubemanager.cluster.domain.model            # 도메인 모델
com.kubemanager.cluster.domain.exception        # 도메인 예외
com.kubemanager.cluster.config                  # Spring 설정
```

### 2.3 API 네이밍

```
기본 패턴: /api/v1/{resource-plural}

규칙:
- 리소스명은 복수형 kebab-case
- 동사 금지 (REST 원칙)
- 중첩 리소스는 2단계까지만 허용
- 필터/정렬/페이징은 쿼리 파라미터

예시:
GET    /api/v1/clusters                          # 클러스터 목록
POST   /api/v1/clusters                          # 클러스터 등록
GET    /api/v1/clusters/{clusterId}              # 클러스터 상세
PUT    /api/v1/clusters/{clusterId}              # 클러스터 수정
DELETE /api/v1/clusters/{clusterId}              # 클러스터 삭제
GET    /api/v1/clusters/{clusterId}/nodes        # 클러스터의 노드 목록
POST   /api/v1/clusters/{clusterId}/health-check # 예외: 동작형은 POST

K8s 리소스 프록시:
GET    /api/v1/clusters/{clusterId}/k8s/pods
GET    /api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/deployments

실시간 스트림:
GET    /api/v1/clusters/{clusterId}/watch/pods   # SSE (text/event-stream)
WS     /api/v1/clusters/{clusterId}/exec         # WebSocket (Pod exec)

쿼리 파라미터:
?page=1&size=20                   # 페이징
?sort=name,asc                    # 정렬
?namespace=default                # 필터
?labelSelector=app%3Dnginx        # K8s 라벨 셀렉터
```

### 2.4 DB 네이밍

| 대상 | 규칙 | 예시 |
|------|------|------|
| 테이블 | snake_case, 복수형 | `clusters`, `audit_logs`, `workspace_members` |
| 컬럼 | snake_case | `cluster_name`, `created_at`, `is_active` |
| PK | `id` (BIGSERIAL) | `id` |
| FK | `{참조테이블_단수}_id` | `cluster_id`, `user_id` |
| Boolean | `is_` 또는 `has_` 접두사 | `is_active`, `has_tunnel` |
| 시간 | `_at` 접미사 | `created_at`, `updated_at`, `deleted_at` |
| 인덱스 | `idx_{table}_{columns}` | `idx_clusters_status`, `idx_audit_logs_user_created` |
| 유니크 제약 | `uq_{table}_{columns}` | `uq_clusters_name` |
| FK 제약 | `fk_{table}_{ref_table}` | `fk_role_bindings_users` |

### 2.5 프론트엔드 파일/폴더 네이밍

```
features/                     # 기능별 모듈 (kebab-case)
├── cluster/
│   ├── components/           # 기능 전용 컴포넌트 (PascalCase.tsx)
│   │   ├── ClusterCard.tsx
│   │   └── ClusterRegisterForm.tsx
│   ├── hooks/                # 기능 전용 훅 (camelCase.ts)
│   │   └── useClusterList.ts
│   ├── api/                  # API 호출 함수 (camelCase.ts)
│   │   └── clusterApi.ts
│   ├── types/                # 타입 정의 (camelCase.ts)
│   │   └── cluster.ts
│   └── index.ts              # 공개 API (barrel export)

components/                   # 공통 컴포넌트
├── ui/                       # shadcn/ui 컴포넌트 (kebab-case)
│   ├── button.tsx
│   └── data-table.tsx
├── layout/                   # 레이아웃 컴포넌트 (PascalCase.tsx)
│   ├── Sidebar.tsx
│   └── Header.tsx
└── shared/                   # 공유 비즈니스 컴포넌트
    ├── ResourceTable.tsx
    ├── YamlEditor.tsx
    └── PodTerminal.tsx
```

---

## 3. Git 전략

### 3.1 브랜치 전략 (Git Flow 간소화)

```
main                    # 프로덕션 릴리스 (태그로 버전 관리)
├── develop             # 개발 통합 브랜치
│   ├── feature/*       # 기능 개발
│   ├── fix/*           # 버그 수정
│   └── refactor/*      # 리팩토링
├── release/*           # 릴리스 준비
└── hotfix/*            # 긴급 수정 (main에서 분기)
```

#### 브랜치 네이밍

```
feature/{service}/{short-description}
fix/{service}/{short-description}
refactor/{service}/{short-description}
release/{version}
hotfix/{version}/{short-description}

예시:
feature/km-auth/jwt-authentication
feature/km-console/cluster-dashboard
fix/km-resource/pod-list-pagination
refactor/km-common/error-handling
release/0.1.0
hotfix/0.1.1/auth-token-expiry
```

### 3.2 커밋 메시지 컨벤션 (Conventional Commits)

```
<type>(<scope>): <subject>

<body>

<footer>
```

#### Type 정의

| Type | 설명 | 예시 |
|------|------|------|
| `feat` | 새로운 기능 | `feat(km-auth): JWT 토큰 발급 구현` |
| `fix` | 버그 수정 | `fix(km-resource): Pod 목록 페이징 오류 수정` |
| `docs` | 문서 변경 | `docs: API 설계 문서 추가` |
| `style` | 코드 포매팅 (기능 변경 없음) | `style(km-cluster): import 정리` |
| `refactor` | 리팩토링 (기능 변경 없음) | `refactor(km-common): 에러 핸들링 통합` |
| `test` | 테스트 추가/수정 | `test(km-auth): 로그인 통합 테스트 추가` |
| `chore` | 빌드/설정 변경 | `chore: Gradle 의존성 업데이트` |
| `perf` | 성능 개선 | `perf(km-resource): Informer 캐시 최적화` |
| `ci` | CI/CD 설정 | `ci: GitHub Actions 워크플로 추가` |

#### Scope 정의

```
km-gateway, km-auth, km-cluster, km-resource, km-workspace,
km-monitor, km-logging, km-devops, km-appstore, km-edge,
km-notification, km-common, km-console, deploy, docs
```

#### 규칙
- subject는 50자 이내, 영문, 소문자 시작, 마침표 없음
- body는 72자 줄바꿈, "왜" 변경했는지 설명
- Breaking Change는 footer에 `BREAKING CHANGE:` 명시
- 이슈 참조: `Closes #123`, `Refs #456`

```
feat(km-cluster): 멀티 클러스터 Tunnel Proxy 연결 지원

기존에는 Direct Connection만 지원했으나, NAT/방화벽 뒤의
클러스터 연결을 위해 SSH 터널 기반 프록시 방식을 추가합니다.

- Tunnel Server/Agent 컴포넌트 구현
- 클러스터 등록 시 connection_type 선택 가능
- Agent heartbeat 기반 연결 상태 모니터링

Closes #45
```

### 3.3 태그 & 버전 전략 (Semantic Versioning)

```
v{MAJOR}.{MINOR}.{PATCH}

MAJOR: 호환되지 않는 API 변경
MINOR: 하위 호환 기능 추가
PATCH: 하위 호환 버그 수정

예시: v0.1.0, v0.2.0, v1.0.0

Pre-release: v1.0.0-alpha.1, v1.0.0-beta.1, v1.0.0-rc.1
```

### 3.4 PR 규칙

- PR 제목은 커밋 메시지 컨벤션 따름
- PR 템플릿 필수 항목: Summary, Changes, Test Plan, Checklist
- 최소 1명 리뷰 승인 필수
- CI 통과 필수 (빌드, 테스트, 린트)
- Squash merge 사용 (develop 브랜치)

---

## 4. 환경 설정 표준

### 4.1 환경 구분

| 환경 | 용도 | 특징 |
|------|------|------|
| `local` | 로컬 개발 | Docker Compose, H2/로컬 PostgreSQL |
| `dev` | 개발 서버 | 공유 K8s 클러스터, 개발용 DB |
| `staging` | 스테이징 | 프로덕션 미러, 실제 K8s 클러스터 연동 |
| `prod` | 프로덕션 | HA 구성, 실제 운영 환경 |

### 4.2 설정 파일 구조 (Backend)

```
src/main/resources/
├── application.yml              # 공통 설정
├── application-local.yml        # 로컬 환경
├── application-dev.yml          # 개발 환경
├── application-staging.yml      # 스테이징 환경
└── application-prod.yml         # 프로덕션 환경
```

#### 설정 네이밍 규칙

```yaml
# 그룹: km.{service}.{feature}
km:
  auth:
    jwt:
      secret: ${KM_AUTH_JWT_SECRET}
      expiration: 3600
      refresh-expiration: 604800
  cluster:
    health-check:
      interval: 30s
      timeout: 10s
    tunnel:
      server-port: 8443

# Spring 관련 설정은 spring. 그대로 사용
spring:
  datasource:
    url: ${KM_DB_URL}
    username: ${KM_DB_USERNAME}
    password: ${KM_DB_PASSWORD}
```

#### 시크릿 관리 규칙
- 모든 시크릿은 환경 변수로 주입 (`${ENV_VAR}`)
- `.env` 파일은 `.gitignore`에 포함
- 프로덕션은 K8s Secret 또는 Vault 사용
- 환경 변수 네이밍: `KM_{SERVICE}_{KEY}` (UPPER_SNAKE_CASE)

```
KM_DB_URL=jdbc:postgresql://localhost:5432/kubemanager
KM_DB_USERNAME=kubemanager
KM_DB_PASSWORD=secret
KM_AUTH_JWT_SECRET=my-jwt-secret
KM_REDIS_HOST=localhost
KM_REDIS_PORT=6379
```

### 4.3 설정 파일 구조 (Frontend)

```
km-console/
├── .env                    # 기본값 (git 추적)
├── .env.local              # 로컬 오버라이드 (git 무시)
├── .env.development        # 개발 환경
├── .env.staging            # 스테이징 환경
└── .env.production         # 프로덕션 환경
```

```bash
# 네이밍: VITE_{CATEGORY}_{KEY}
VITE_API_BASE_URL=http://localhost:8080
VITE_WS_BASE_URL=ws://localhost:8080
VITE_APP_TITLE=KubeManager
VITE_DEFAULT_LOCALE=ko
```

### 4.4 포트 표준

| 서비스 | 포트 | 설명 |
|--------|------|------|
| `km-gateway` | 8080 | API Gateway (외부 노출) |
| `km-auth` | 8081 | 인증 서비스 |
| `km-cluster` | 8082 | 클러스터 관리 |
| `km-resource` | 8083 | K8s 리소스 관리 |
| `km-workspace` | 8084 | 워크스페이스 관리 |
| `km-monitor` | 8085 | 모니터링 |
| `km-logging` | 8086 | 로깅 |
| `km-devops` | 8087 | CI/CD |
| `km-appstore` | 8088 | 앱 스토어 |
| `km-edge` | 8089 | 엣지 관리 |
| `km-notification` | 8090 | 알림 |
| `km-console` | 3000 | 프론트엔드 (dev server) |
| PostgreSQL | 5432 | 메인 DB |
| Redis | 6379 | 캐시/세션 |
| MinIO | 9000/9001 | 오브젝트 스토리지 |
| Kafka | 9092 | 메시지 브로커 |

---

## 5. 공통 에러 코드 체계

### 5.1 에러 코드 형식

```
KM-{SERVICE}-{CATEGORY}{NUMBER}

SERVICE:  AUTH, CLU, RES, WKS, MON, LOG, DEV, APP, EDG, NTF, GW, CMN
CATEGORY: A(인증), V(검증), N(미발견), C(충돌), S(서버), K(K8s), P(권한)
NUMBER:   001~999
```

### 5.2 공통 에러 코드 (KM-CMN)

| 코드 | HTTP | 설명 |
|------|------|------|
| `KM-CMN-A001` | 401 | 인증 토큰 없음 |
| `KM-CMN-A002` | 401 | 인증 토큰 만료 |
| `KM-CMN-A003` | 401 | 인증 토큰 무효 |
| `KM-CMN-P001` | 403 | 권한 부족 |
| `KM-CMN-P002` | 403 | 리소스 접근 거부 |
| `KM-CMN-V001` | 400 | 요청 바디 검증 실패 |
| `KM-CMN-V002` | 400 | 필수 파라미터 누락 |
| `KM-CMN-V003` | 400 | 잘못된 파라미터 형식 |
| `KM-CMN-N001` | 404 | 리소스 미발견 |
| `KM-CMN-C001` | 409 | 리소스 충돌 (이미 존재) |
| `KM-CMN-C002` | 409 | 낙관적 잠금 충돌 |
| `KM-CMN-S001` | 500 | 내부 서버 오류 |
| `KM-CMN-S002` | 503 | 서비스 일시 불가 |
| `KM-CMN-S003` | 504 | 게이트웨이 타임아웃 |

### 5.3 서비스별 에러 코드 예시

#### Auth 서비스 (KM-AUTH)

| 코드 | HTTP | 설명 |
|------|------|------|
| `KM-AUTH-A001` | 401 | 잘못된 자격 증명 (ID/PW) |
| `KM-AUTH-A002` | 401 | 계정 비활성화 |
| `KM-AUTH-A003` | 401 | 리프레시 토큰 만료 |
| `KM-AUTH-C001` | 409 | 사용자명 중복 |
| `KM-AUTH-C002` | 409 | 이메일 중복 |
| `KM-AUTH-V001` | 400 | 비밀번호 정책 미충족 |

#### Cluster 서비스 (KM-CLU)

| 코드 | HTTP | 설명 |
|------|------|------|
| `KM-CLU-N001` | 404 | 클러스터 미발견 |
| `KM-CLU-C001` | 409 | 클러스터 이름 중복 |
| `KM-CLU-K001` | 502 | K8s API 서버 연결 실패 |
| `KM-CLU-K002` | 502 | K8s API 인증 실패 |
| `KM-CLU-K003` | 504 | K8s API 타임아웃 |
| `KM-CLU-V001` | 400 | 잘못된 kubeconfig 형식 |

#### Resource 서비스 (KM-RES)

| 코드 | HTTP | 설명 |
|------|------|------|
| `KM-RES-K001` | 502 | K8s 리소스 생성 실패 |
| `KM-RES-K002` | 502 | K8s 리소스 수정 실패 |
| `KM-RES-K003` | 502 | K8s 리소스 삭제 실패 |
| `KM-RES-K004` | 409 | K8s 리소스 버전 충돌 |
| `KM-RES-V001` | 400 | 잘못된 YAML 형식 |
| `KM-RES-V002` | 400 | K8s 스키마 검증 실패 |
| `KM-RES-P001` | 403 | K8s RBAC 권한 부족 |

### 5.4 에러 응답 형식 (표준)

```json
{
  "error": {
    "code": "KM-CLU-K001",
    "message": "K8s API 서버에 연결할 수 없습니다.",
    "detail": "Connection refused: https://10.0.0.1:6443",
    "timestamp": "2026-02-20T10:30:00Z",
    "traceId": "abc-123-def-456",
    "path": "/api/v1/clusters/prod-01/health-check",
    "validationErrors": null
  }
}
```

#### 검증 에러 응답 (400)

```json
{
  "error": {
    "code": "KM-CMN-V001",
    "message": "요청 데이터 검증에 실패했습니다.",
    "detail": null,
    "timestamp": "2026-02-20T10:30:00Z",
    "traceId": "abc-123-def-456",
    "path": "/api/v1/clusters",
    "validationErrors": [
      {
        "field": "name",
        "message": "클러스터 이름은 필수입니다.",
        "rejectedValue": null
      },
      {
        "field": "kubeconfig",
        "message": "올바른 kubeconfig 형식이 아닙니다.",
        "rejectedValue": "invalid-yaml"
      }
    ]
  }
}
```

### 5.5 프론트엔드 에러 처리 표준

```typescript
// 에러 응답 타입 정의
type ApiError = {
  error: {
    code: string;
    message: string;
    detail: string | null;
    timestamp: string;
    traceId: string;
    path: string;
    validationErrors: ValidationError[] | null;
  };
};

type ValidationError = {
  field: string;
  message: string;
  rejectedValue: unknown;
};

// TanStack Query 글로벌 에러 핸들러
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: (failureCount, error) => {
        if (error instanceof ApiError) {
          // 401: 토큰 갱신 시도 후 재시도
          // 403, 404: 재시도 안함
          // 5xx: 최대 3회 재시도
          const status = error.status;
          if (status === 401) return failureCount < 1;
          if (status === 403 || status === 404) return false;
          return failureCount < 3;
        }
        return failureCount < 3;
      },
    },
  },
});
```

---

## 6. 로깅 표준

### 6.1 로그 레벨 사용 기준

| 레벨 | 용도 | 예시 |
|------|------|------|
| `ERROR` | 즉시 대응 필요한 오류 | DB 연결 실패, K8s API 인증 실패 |
| `WARN` | 잠재적 문제, 대응 권장 | 재시도 발생, 느린 쿼리, 캐시 미스 |
| `INFO` | 주요 비즈니스 이벤트 | 클러스터 등록, 사용자 로그인, 리소스 생성 |
| `DEBUG` | 디버깅용 상세 정보 | API 요청/응답, K8s Watch 이벤트 |
| `TRACE` | 매우 상세한 추적 | 메서드 진입/퇴장, 변수 값 (프로덕션 미사용) |

### 6.2 로그 포맷 (JSON 구조화)

```json
{
  "timestamp": "2026-02-20T10:30:00.123Z",
  "level": "INFO",
  "logger": "c.k.cluster.application.service.RegisterClusterService",
  "message": "Cluster registered successfully",
  "traceId": "abc-123-def-456",
  "spanId": "span-789",
  "service": "km-cluster",
  "context": {
    "clusterId": "prod-01",
    "clusterName": "production",
    "userId": "user-001"
  }
}
```

### 6.3 민감 데이터 마스킹

```
마스킹 대상:
- 비밀번호, 토큰, API 키
- kubeconfig 내용
- Secret 데이터
- 개인정보 (이메일, 전화번호)

마스킹 방식: 앞 4자리만 표시, 나머지 ****
예: "eyJhbGc****", "user@****"
```

---

## 7. 보안 표준

### 7.1 인증/인가 흐름

```
1. 사용자 → km-gateway: 요청 + JWT Access Token
2. km-gateway: JWT 검증 (서명, 만료)
3. km-gateway → 대상 서비스: 요청 + 사용자 컨텍스트 헤더
4. 대상 서비스: 플랫폼 RBAC 확인
5. 대상 서비스 → K8s: Impersonation으로 K8s RBAC 위임

헤더 전파:
X-User-Id: {userId}
X-User-Name: {username}
X-User-Roles: {role1,role2}
X-Request-Id: {uuid}
X-Trace-Id: {traceId}
```

### 7.2 보안 규칙

| 규칙 | 설명 |
|------|------|
| HTTPS 필수 | 프로덕션 환경 TLS 1.3 |
| JWT 만료 | Access: 1시간, Refresh: 7일 |
| 비밀번호 정책 | 최소 8자, 대소문자+숫자+특수문자 |
| 비밀번호 해싱 | BCrypt (strength 12) |
| Rate Limiting | 로그인: 5회/분, API: 100회/분 |
| CORS | 허용 origin 화이트리스트 |
| XSS 방지 | Content-Security-Policy 헤더 |
| SQL Injection | JPA 파라미터 바인딩 필수 (raw SQL 금지) |
| 감사 로그 | 모든 CUD 작업, 로그인/로그아웃 기록 |

---

## 8. 코드 품질 도구

### 8.1 Backend

| 도구 | 용도 | 실행 시점 |
|------|------|-----------|
| `google-java-format` | 코드 포매팅 | pre-commit hook |
| `Checkstyle` | 스타일 검사 | CI build |
| `SpotBugs` | 버그 패턴 탐지 | CI build |
| `JaCoCo` | 코드 커버리지 (목표: 70%+) | CI build |
| `OWASP Dependency-Check` | 취약 의존성 검사 | CI weekly |
| `SonarQube` (선택) | 종합 코드 품질 | CI build |

### 8.2 Frontend

| 도구 | 용도 | 실행 시점 |
|------|------|-----------|
| `ESLint` | 코드 린트 | pre-commit hook, CI |
| `Prettier` | 코드 포매팅 | pre-commit hook |
| `TypeScript strict mode` | 타입 안전성 | 빌드 시 |
| `Vitest` | 단위 테스트 | CI build |
| `Playwright` | E2E 테스트 | CI build |

### 8.3 Pre-commit Hook 설정

```bash
# Backend: .git/hooks/pre-commit
google-java-format --replace $(git diff --cached --name-only --diff-filter=ACM | grep '\.java$')
./gradlew checkstyleMain -p km-common -p km-auth -p km-cluster -p km-resource

# Frontend: husky + lint-staged
# package.json
{
  "lint-staged": {
    "*.{ts,tsx}": ["eslint --fix", "prettier --write"],
    "*.{json,md,yml}": ["prettier --write"]
  }
}
```

---

## 부록: 의사결정 기록 (ADR)

### ADR 템플릿

모든 주요 기술적 결정은 `docs/adr/` 디렉토리에 기록합니다.

```
docs/adr/
├── 0001-use-hexagonal-architecture.md
├── 0002-use-fabric8-kubernetes-client.md
├── 0003-use-sse-for-k8s-watch.md
└── template.md
```

#### ADR 형식

```markdown
# ADR-{NUMBER}: {제목}

## 상태
Accepted | Proposed | Deprecated | Superseded by ADR-{N}

## 컨텍스트
이 결정이 필요한 배경과 맥락

## 결정
선택한 방안과 이유

## 대안
고려했으나 선택하지 않은 방안들과 그 이유

## 결과
이 결정으로 인한 긍정적/부정적 영향
```
