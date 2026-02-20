# Stage 7: Test Strategy

> KubeManager 프로젝트의 백엔드/프론트엔드 테스트 전략, 테스트 유형별 도구/패턴, 커버리지 목표, CI 통합, 테스트 데이터 관리를 정의합니다.

---

## 1. 테스트 피라미드 & 목표

```
                    ┌─────────────┐
                    │   E2E 테스트  │  5% — 핵심 사용자 시나리오
                    │  (Playwright) │
                    ├─────────────┤
                  ┌─┤  통합 테스트   ├─┐  25% — API, DB, K8s 연동
                  │ │(Testcontainers)│ │
                  │ ├───────────────┤ │
                ┌─┤ │  단위 테스트    │ ├─┐  70% — 비즈니스 로직, 컴포넌트
                │ │ │ (JUnit/Vitest) │ │ │
                │ │ └───────────────┘ │ │
                └─┴───────────────────┴─┘
```

### 커버리지 목표

| 계층 | 목표 | 측정 도구 |
|------|------|-----------|
| **Backend 전체** | 70% line coverage | JaCoCo |
| Backend domain/ | 90%+ | JaCoCo |
| Backend application/service/ | 85%+ | JaCoCo |
| Backend adapter/ | 60%+ | JaCoCo |
| **Frontend 전체** | 70% line coverage | Vitest (v8) |
| Frontend hooks/ | 85%+ | Vitest |
| Frontend lib/ | 90%+ | Vitest |
| Frontend components/ | 60%+ | Vitest |

---

## 2. 백엔드 테스트 전략

### 2.1 단위 테스트 (Unit Test)

**대상**: domain/, application/service/, lib/utils/

**도구**: JUnit 5 + Mockito + AssertJ

```
[RULE] 모든 UseCase Service에 단위 테스트 필수
[RULE] 도메인 모델 검증 로직 테스트 필수
[RULE] 아웃바운드 포트는 Mockito @Mock으로 모킹
[RULE] 테스트 클래스명: {대상클래스}Test.java
[RULE] 테스트 메서드명: should_{기대결과}_when_{조건} 또는 한글 @DisplayName
```

#### 유스케이스 서비스 단위 테스트 패턴

```java
// application/service/RegisterClusterServiceTest.java
@ExtendWith(MockitoExtension.class)
class RegisterClusterServiceTest {

    @Mock ClusterPersistencePort persistencePort;
    @Mock ClusterKubernetesPort kubernetesPort;
    @Mock ClusterEventPort eventPort;
    @InjectMocks RegisterClusterService sut;

    @Test
    @DisplayName("유효한 kubeconfig로 클러스터 등록에 성공한다")
    void should_register_cluster_when_valid_kubeconfig() {
        // given
        var command = new RegisterClusterCommand(
            "prod-01", "Production", DIRECT, VALID_KUBECONFIG);
        given(persistencePort.existsByName("prod-01")).willReturn(false);
        given(kubernetesPort.testConnection(VALID_KUBECONFIG))
            .willReturn(new KubernetesConnectionInfo("v1.29.2", 5));
        given(persistencePort.save(any(Cluster.class)))
            .willAnswer(inv -> {
                var c = inv.getArgument(0, Cluster.class);
                return c.withId(1L);
            });

        // when
        var result = sut.execute(command);

        // then
        assertThat(result.name()).isEqualTo("prod-01");
        assertThat(result.version()).isEqualTo("v1.29.2");
        then(eventPort).should().publish(any(ClusterRegistered.class));
    }

    @Test
    @DisplayName("중복 이름이면 ConflictException을 던진다")
    void should_throw_conflict_when_duplicate_name() {
        // given
        var command = new RegisterClusterCommand(
            "prod-01", "Production", DIRECT, VALID_KUBECONFIG);
        given(persistencePort.existsByName("prod-01")).willReturn(true);

        // when & then
        assertThatThrownBy(() -> sut.execute(command))
            .isInstanceOf(KmException.class)
            .extracting("errorCode")
            .isEqualTo(ClusterErrorCode.CLUSTER_NAME_DUPLICATED);

        then(kubernetesPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("K8s 연결 실패 시 예외를 던진다")
    void should_throw_when_k8s_connection_fails() {
        // given
        var command = new RegisterClusterCommand(
            "prod-01", "Production", DIRECT, INVALID_KUBECONFIG);
        given(persistencePort.existsByName("prod-01")).willReturn(false);
        given(kubernetesPort.testConnection(INVALID_KUBECONFIG))
            .willThrow(new KmException(ClusterErrorCode.K8S_CONNECTION_FAILED));

        // when & then
        assertThatThrownBy(() -> sut.execute(command))
            .isInstanceOf(KmException.class)
            .extracting("errorCode")
            .isEqualTo(ClusterErrorCode.K8S_CONNECTION_FAILED);

        then(persistencePort).should(never()).save(any());
    }
}
```

#### 도메인 모델 단위 테스트 패턴

```java
// domain/model/ClusterTest.java
class ClusterTest {

    @Test
    @DisplayName("Cluster.create()는 PENDING 상태로 생성한다")
    void should_create_with_pending_status() {
        var cluster = Cluster.create("test", "Test", DIRECT, "kubeconfig", "v1.29", 3);
        assertThat(cluster.status()).isInstanceOf(ClusterStatus.Pending.class);
        assertThat(cluster.name()).isEqualTo("test");
    }

    @Test
    @DisplayName("ClusterStatus sealed interface 패턴 매칭")
    void should_match_status_patterns() {
        ClusterStatus status = new ClusterStatus.Connected("v1.29.2", 5, Instant.now());
        var description = switch (status) {
            case ClusterStatus.Connected c -> "Online: " + c.version();
            case ClusterStatus.Disconnected d -> "Offline";
            case ClusterStatus.Degraded g -> "Degraded";
            case ClusterStatus.Pending p -> "Pending";
        };
        assertThat(description).startsWith("Online: v1.29.2");
    }
}
```

### 2.2 통합 테스트 (Integration Test)

**대상**: adapter/in/rest/ (Controller), adapter/out/persistence/ (Repository), 서비스 간 연동

**도구**: Spring Boot Test + Testcontainers + @SpringBootTest / @WebMvcTest / @DataJpaTest

```
[RULE] 통합 테스트는 @Tag("integration") 표시
[RULE] DB 테스트는 Testcontainers PostgreSQL 사용 (H2 금지)
[RULE] 테스트 간 격리: @Transactional 또는 @DirtiesContext
[RULE] 테스트 프로파일: application-test.yml
```

#### 공통 테스트 인프라 설정

```java
// 모든 통합 테스트의 부모 클래스
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("integration")
public abstract class IntegrationTestBase {

    @Container
    static final PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("km_test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static final GenericContainer<?> redis =
        new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }
}
```

#### Controller 통합 테스트 패턴

```java
// adapter/in/rest/ClusterControllerIntegrationTest.java
@WebMvcTest(ClusterController.class)
@Import({SecurityTestConfig.class, TestObjectMapperConfig.class})
@Tag("integration")
class ClusterControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean RegisterClusterUseCase registerClusterUseCase;
    @MockBean ListClustersUseCase listClustersUseCase;

    @Test
    @DisplayName("POST /api/v1/clusters - 클러스터 등록 성공")
    @WithMockKmUser(roles = "PLATFORM_ADMIN")
    void should_register_cluster_successfully() throws Exception {
        // given
        var request = new RegisterClusterRequest("prod-01", "Production", "DIRECT", KUBECONFIG);
        var expected = new ClusterInfo(1L, "prod-01", "Production", "CONNECTED", "v1.29.2", 5);
        given(registerClusterUseCase.execute(any())).willReturn(expected);

        // when & then
        mockMvc.perform(post("/api/v1/clusters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.name").value("prod-01"))
            .andExpect(jsonPath("$.data.status").value("CONNECTED"))
            .andExpect(jsonPath("$.data.version").value("v1.29.2"));
    }

    @Test
    @DisplayName("POST /api/v1/clusters - 검증 실패 시 400")
    @WithMockKmUser(roles = "PLATFORM_ADMIN")
    void should_return_400_when_validation_fails() throws Exception {
        var request = new RegisterClusterRequest("", null, "INVALID", null);

        mockMvc.perform(post("/api/v1/clusters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data.code").value("KM-CMN-V001"))
            .andExpect(jsonPath("$.data.validationErrors").isArray());
    }

    @Test
    @DisplayName("POST /api/v1/clusters - 권한 없으면 403")
    @WithMockKmUser(roles = "WORKSPACE_MEMBER")
    void should_return_403_when_insufficient_role() throws Exception {
        mockMvc.perform(post("/api/v1/clusters")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isForbidden());
    }
}
```

#### Repository 통합 테스트 패턴

```java
// adapter/out/persistence/ClusterPersistenceAdapterTest.java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Tag("integration")
class ClusterPersistenceAdapterTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired ClusterJpaRepository jpaRepository;

    ClusterPersistenceAdapter sut;
    ClusterEntityMapper mapper = Mappers.getMapper(ClusterEntityMapper.class);

    @BeforeEach
    void setUp() {
        sut = new ClusterPersistenceAdapter(jpaRepository, mapper);
    }

    @Test
    @DisplayName("클러스터 저장 후 조회")
    void should_save_and_find_cluster() {
        // given
        var cluster = Cluster.create("test", "Test", DIRECT, "kc", "v1.29", 3);

        // when
        var saved = sut.save(cluster);
        var found = sut.findById(saved.id());

        // then
        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("test");
    }

    @Test
    @DisplayName("이름 중복 체크")
    void should_check_name_exists() {
        sut.save(Cluster.create("existing", "Existing", DIRECT, "kc", "v1.29", 3));
        assertThat(sut.existsByName("existing")).isTrue();
        assertThat(sut.existsByName("non-existing")).isFalse();
    }
}
```

### 2.3 K8s API 모킹 테스트

**도구**: Fabric8 KubernetesMockServer

```java
// adapter/out/kubernetes/ClusterKubernetesAdapterTest.java
@EnableKubernetesMockClient(crud = true)
@Tag("integration")
class ClusterKubernetesAdapterTest {

    KubernetesClient client;       // Fabric8 MockServer 자동 주입
    KubernetesMockServer server;   // MockServer 접근용

    ClusterKubernetesAdapter sut;

    @BeforeEach
    void setUp() {
        sut = new ClusterKubernetesAdapter(client);
    }

    @Test
    @DisplayName("K8s 버전 정보를 조회한다")
    void should_get_cluster_version() {
        // Fabric8 MockServer는 기본 버전 정보를 제공
        var info = sut.testConnection(client.getConfiguration().toKubeconfig());
        assertThat(info.version()).isNotEmpty();
    }

    @Test
    @DisplayName("Pod 목록을 조회한다")
    void should_list_pods() {
        // given
        client.pods().inNamespace("default").create(
            new PodBuilder()
                .withNewMetadata().withName("test-pod").endMetadata()
                .withNewSpec().addNewContainer().withName("app").withImage("nginx").endContainer().endSpec()
                .build()
        );

        // when
        var pods = sut.listPods("default", null);

        // then
        assertThat(pods).hasSize(1);
        assertThat(pods.get(0).getMetadata().getName()).isEqualTo("test-pod");
    }

    @Test
    @DisplayName("존재하지 않는 리소스 조회 시 404 매핑")
    void should_map_404_to_not_found() {
        server.expect()
            .get().withPath("/api/v1/namespaces/default/pods/nonexistent")
            .andReturn(404, new StatusBuilder().withCode(404).withMessage("not found").build())
            .once();

        assertThatThrownBy(() -> sut.getPod("default", "nonexistent"))
            .isInstanceOf(KmException.class)
            .extracting("errorCode")
            .isEqualTo(KubernetesErrorCode.K8S_RESOURCE_NOT_FOUND);
    }
}
```

### 2.4 아키텍처 테스트 (ArchUnit)

```java
// architecture/HexagonalArchitectureTest.java
@AnalyzeClasses(packages = "com.kubemanager", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domain_should_not_depend_on_other_layers =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..adapter..", "..application..", "..config..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_adapters =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule inbound_should_not_depend_on_outbound =
        noClasses().that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter.out..");

    @ArchTest
    static final ArchRule services_should_implement_use_case =
        classes().that().resideInAPackage("..application.service..")
            .should().implement(simpleNameEndingWith("UseCase"));

    @ArchTest
    static final ArchRule domain_should_not_use_spring =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");

    @ArchTest
    static final ArchRule controllers_should_only_depend_on_use_cases =
        classes().that().resideInAPackage("..adapter.in.rest..")
            .and().haveSimpleNameEndingWith("Controller")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage(
                "..adapter.in.rest..",
                "..application.port.in..",
                "..domain.model..",
                "com.kubemanager.common..",
                "org.springframework..",
                "java..", "javax.."
            );
}
```

### 2.5 테스트 프로파일 설정

```yaml
# src/test/resources/application-test.yml
spring:
  datasource:
    # Testcontainers가 동적으로 설정
    url: ${TEST_DB_URL}
    username: ${TEST_DB_USERNAME}
    password: ${TEST_DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: true
  flyway:
    enabled: true

km:
  auth:
    jwt:
      secret: "dGVzdC1zZWNyZXQta2V5LWZvci1rdWJlbWFuYWdlci10ZXN0aW5n"
      access-expiration: 3600
      refresh-expiration: 86400

logging:
  level:
    com.kubemanager: DEBUG
    org.springframework.test: INFO
```

---

## 3. 프론트엔드 테스트 전략

### 3.1 단위 테스트 (Unit Test)

**대상**: hooks/, lib/utils/, stores/, api/

**도구**: Vitest + @testing-library/react

```
[RULE] 모든 커스텀 훅에 단위 테스트 필수
[RULE] 유틸리티 함수에 단위 테스트 필수
[RULE] 테스트 파일명: {대상}.test.ts(x)
[RULE] 테스트 파일 위치: 대상 파일과 같은 디렉토리
```

#### 유틸리티 함수 테스트 패턴

```typescript
// lib/utils/format.test.ts
import { describe, it, expect } from 'vitest';
import { formatBytes, formatCpu, formatAge } from './format';

describe('formatBytes', () => {
  it('0바이트를 "0 B"로 포맷한다', () => {
    expect(formatBytes(0)).toBe('0 B');
  });

  it('바이트를 Ki 단위로 변환한다', () => {
    expect(formatBytes(1024)).toBe('1.0 Ki');
  });

  it('바이트를 Gi 단위로 변환한다', () => {
    expect(formatBytes(1073741824)).toBe('1.0 Gi');
  });

  it('소수점 자릿수를 지정할 수 있다', () => {
    expect(formatBytes(1536, 2)).toBe('1.50 Ki');
  });
});

describe('formatCpu', () => {
  it('1000m 미만은 m 단위로 표시한다', () => {
    expect(formatCpu(500)).toBe('500m');
  });

  it('1000m 이상은 코어 단위로 표시한다', () => {
    expect(formatCpu(2000)).toBe('2.0');
  });
});

describe('formatAge', () => {
  it('60초 미만은 초 단위로 표시한다', () => {
    const date = new Date(Date.now() - 30 * 1000).toISOString();
    expect(formatAge(date)).toBe('30s');
  });

  it('24시간 미만은 시간 단위로 표시한다', () => {
    const date = new Date(Date.now() - 2 * 3600 * 1000).toISOString();
    expect(formatAge(date)).toBe('2h');
  });

  it('24시간 이상은 일 단위로 표시한다', () => {
    const date = new Date(Date.now() - 3 * 86400 * 1000).toISOString();
    expect(formatAge(date)).toBe('3d');
  });
});
```

#### K8s 유틸리티 테스트 패턴

```typescript
// lib/utils/k8s.test.ts
import { describe, it, expect } from 'vitest';
import { getPodStatus, getPodReadyCount, getPodRestartCount } from './k8s';

describe('getPodStatus', () => {
  it('삭제 중인 Pod은 Terminating을 반환한다', () => {
    const pod = makePod({ deletionTimestamp: '2026-01-01T00:00:00Z' });
    expect(getPodStatus(pod)).toBe('Terminating');
  });

  it('Waiting 상태의 이유를 반환한다', () => {
    const pod = makePod({
      containerStatuses: [
        { state: { waiting: { reason: 'CrashLoopBackOff' } }, ready: false, restartCount: 5 },
      ],
    });
    expect(getPodStatus(pod)).toBe('CrashLoopBackOff');
  });

  it('정상 Pod은 phase를 반환한다', () => {
    const pod = makePod({ phase: 'Running' });
    expect(getPodStatus(pod)).toBe('Running');
  });
});

// 테스트 헬퍼
function makePod(overrides: Partial<any> = {}): K8sPod {
  return {
    metadata: { name: 'test', namespace: 'default', uid: '123', ...overrides },
    spec: { containers: [{ name: 'app' }] },
    status: {
      phase: 'Running',
      containerStatuses: [{ ready: true, restartCount: 0, state: { running: {} } }],
      ...overrides,
    },
  } as K8sPod;
}
```

#### 커스텀 훅 테스트 패턴

```typescript
// hooks/useK8sWatch.test.ts
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { renderHook, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useK8sWatch } from './useK8sWatch';

// EventSource 모킹
class MockEventSource {
  listeners: Record<string, ((e: MessageEvent) => void)[]> = {};
  close = vi.fn();
  addEventListener(event: string, handler: (e: MessageEvent) => void) {
    this.listeners[event] = [...(this.listeners[event] ?? []), handler];
  }
  onerror: ((e: Event) => void) | null = null;

  emit(event: string, data: unknown) {
    this.listeners[event]?.forEach((h) =>
      h(new MessageEvent(event, { data: JSON.stringify(data) })),
    );
  }
}

describe('useK8sWatch', () => {
  let mockES: MockEventSource;

  beforeEach(() => {
    mockES = new MockEventSource();
    vi.stubGlobal('EventSource', vi.fn(() => mockES));
  });

  afterEach(() => vi.restoreAllMocks());

  it('ADDED 이벤트로 캐시에 항목을 추가한다', async () => {
    const queryClient = new QueryClient();
    // 초기 캐시 설정
    queryClient.setQueryData(['resources', 'cluster-1', 'pods', 'default', undefined], {
      items: [],
    });

    renderHook(
      () => useK8sWatch({ kind: 'pods', namespace: 'default' }),
      {
        wrapper: ({ children }) => (
          <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
        ),
      },
    );

    // ADDED 이벤트 시뮬레이션
    mockES.emit('ADDED', {
      type: 'ADDED',
      object: { metadata: { name: 'new-pod', uid: 'uid-1' } },
    });

    await waitFor(() => {
      const data = queryClient.getQueryData(['resources', 'cluster-1', 'pods', 'default', undefined]);
      expect(data.items).toHaveLength(1);
    });
  });
});
```

#### Zustand 스토어 테스트 패턴

```typescript
// stores/clusterStore.test.ts
import { describe, it, expect, beforeEach } from 'vitest';
import { useClusterStore } from './clusterStore';

describe('clusterStore', () => {
  beforeEach(() => {
    useClusterStore.setState({
      currentClusterId: null,
      currentNamespace: 'default',
      recentClusters: [],
    });
  });

  it('클러스터를 설정하면 최근 목록에 추가된다', () => {
    useClusterStore.getState().setCluster('cluster-1');

    const state = useClusterStore.getState();
    expect(state.currentClusterId).toBe('cluster-1');
    expect(state.recentClusters).toEqual(['cluster-1']);
  });

  it('클러스터 전환 시 네임스페이스가 default로 초기화된다', () => {
    useClusterStore.getState().setCluster('cluster-1');
    useClusterStore.getState().setNamespace('production');
    useClusterStore.getState().setCluster('cluster-2');

    expect(useClusterStore.getState().currentNamespace).toBe('default');
  });

  it('최근 클러스터는 최대 5개까지 유지된다', () => {
    for (let i = 1; i <= 7; i++) {
      useClusterStore.getState().setCluster(`cluster-${i}`);
    }
    expect(useClusterStore.getState().recentClusters).toHaveLength(5);
    expect(useClusterStore.getState().recentClusters[0]).toBe('cluster-7');
  });
});
```

### 3.2 컴포넌트 테스트

**대상**: components/shared/, features/*/components/

**도구**: Vitest + @testing-library/react + MSW (API 모킹)

```typescript
// components/shared/StatusBadge.test.tsx
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { StatusBadge } from './StatusBadge';

describe('StatusBadge', () => {
  it('Running 상태를 초록색으로 표시한다', () => {
    render(<StatusBadge status="Running" />);
    const badge = screen.getByText('Running');
    expect(badge).toBeInTheDocument();
    expect(badge.className).toContain('bg-green');
  });

  it('Failed 상태를 빨간색으로 표시한다', () => {
    render(<StatusBadge status="Failed" />);
    const badge = screen.getByText('Failed');
    expect(badge.className).toContain('bg-red');
  });

  it('알 수 없는 상태는 회색으로 표시한다', () => {
    render(<StatusBadge status="CustomStatus" />);
    const badge = screen.getByText('CustomStatus');
    expect(badge.className).toContain('bg-gray');
  });
});
```

#### API 모킹 (MSW) 설정

```typescript
// tests/mocks/handlers.ts
import { http, HttpResponse } from 'msw';

export const handlers = [
  http.get('/api/v1/clusters', () => {
    return HttpResponse.json({
      data: {
        items: [
          { id: 1, name: 'prod', status: 'CONNECTED', version: 'v1.29.2', nodeCount: 5 },
          { id: 2, name: 'dev', status: 'CONNECTED', version: 'v1.28.4', nodeCount: 3 },
        ],
        page: 1, size: 20, totalItems: 2, totalPages: 1,
        hasNext: false, hasPrevious: false,
      },
      meta: { requestId: 'test-123', timestamp: '2026-02-20T00:00:00Z' },
    });
  }),

  http.post('/api/v1/auth/login', async ({ request }) => {
    const body = await request.json() as { username: string; password: string };
    if (body.username === 'admin' && body.password === 'password') {
      return HttpResponse.json({
        data: { accessToken: 'mock-token', refreshToken: 'mock-refresh', expiresIn: 3600 },
        meta: { requestId: 'test', timestamp: '2026-02-20T00:00:00Z' },
      });
    }
    return HttpResponse.json(
      { data: { code: 'KM-AUTH-A001', message: '잘못된 자격 증명' } },
      { status: 401 },
    );
  }),
];

// tests/mocks/server.ts
import { setupServer } from 'msw/node';
import { handlers } from './handlers';
export const server = setupServer(...handlers);

// vitest.setup.ts
import { server } from './tests/mocks/server';
beforeAll(() => server.listen({ onUnhandledRequest: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());
```

### 3.3 E2E 테스트 (Playwright)

**대상**: 핵심 사용자 시나리오 (Critical Path)

**도구**: Playwright

```
[RULE] E2E 테스트는 핵심 사용자 시나리오만 커버
[RULE] 테스트 환경: Docker Compose 기반 전체 스택
[RULE] 테스트 데이터: API 시딩 (테스트 전 setUp)
[RULE] 테스트 파일 위치: e2e/ 디렉토리
```

#### Playwright 설정

```typescript
// playwright.config.ts
import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 1 : undefined,
  reporter: [['html'], ['json', { outputFile: 'e2e-results.json' }]],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:3000',
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
  ],
  webServer: process.env.CI ? undefined : {
    command: 'npm run dev',
    port: 3000,
    reuseExistingServer: true,
  },
});
```

#### E2E 테스트 시나리오

```typescript
// e2e/auth.spec.ts
import { test, expect } from '@playwright/test';

test.describe('인증', () => {
  test('로그인 후 대시보드로 이동한다', async ({ page }) => {
    await page.goto('/login');
    await page.fill('[name="username"]', 'admin');
    await page.fill('[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL('/dashboard');
    await expect(page.locator('h1')).toContainText('대시보드');
  });

  test('잘못된 비밀번호로 에러 메시지를 표시한다', async ({ page }) => {
    await page.goto('/login');
    await page.fill('[name="username"]', 'admin');
    await page.fill('[name="password"]', 'wrong');
    await page.click('button[type="submit"]');
    await expect(page.locator('[role="alert"]')).toContainText('자격 증명');
  });
});

// e2e/cluster.spec.ts
test.describe('클러스터 관리', () => {
  test.beforeEach(async ({ page }) => {
    // 로그인
    await loginAsAdmin(page);
  });

  test('클러스터 목록을 표시한다', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page.locator('table')).toBeVisible();
    await expect(page.locator('table tbody tr')).toHaveCount(2); // 시드 데이터
  });

  test('클러스터 상세 페이지에서 노드 목록을 확인한다', async ({ page }) => {
    await page.goto('/clusters');
    await page.click('text=production');
    await expect(page).toHaveURL(/\/clusters\/\d+/);
    await expect(page.locator('text=노드')).toBeVisible();
  });
});

// e2e/resource.spec.ts
test.describe('K8s 리소스 관리', () => {
  test('Deployment 목록을 조회하고 상세 페이지로 이동한다', async ({ page }) => {
    await loginAsAdmin(page);
    await page.goto('/workloads/deployments');
    await expect(page.locator('table')).toBeVisible();
    await page.click('text=nginx');
    await expect(page.locator('text=Overview')).toBeVisible();
    await expect(page.locator('text=YAML')).toBeVisible();
  });

  test('YAML 에디터에서 리소스를 수정한다', async ({ page }) => {
    await loginAsAdmin(page);
    await page.goto('/workloads/deployments');
    await page.click('text=nginx');
    await page.click('text=YAML');
    await expect(page.locator('.monaco-editor')).toBeVisible();
  });
});
```

#### 핵심 E2E 시나리오 목록

| 시나리오 | 설명 | 우선순위 |
|----------|------|----------|
| 로그인/로그아웃 | 인증 전체 흐름 | P0 |
| 대시보드 표시 | 메트릭, 상태 요약 로드 | P0 |
| 클러스터 목록/상세 | 클러스터 정보 표시 | P0 |
| 리소스 목록/상세 | Deployment, Pod 조회 | P0 |
| YAML 편집/적용 | Monaco 에디터 작동 | P0 |
| Pod 로그 조회 | 로그 스트리밍 | P0 |
| Pod 터미널 | xterm.js exec 연결 | P1 |
| 앱 설치 | Helm 앱 설치 흐름 | P1 |
| 사용자 관리 | RBAC 설정 흐름 | P1 |

---

## 4. Vitest 설정

```typescript
// vitest.config.ts
import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';
import tsconfigPaths from 'vite-tsconfig-paths';

export default defineConfig({
  plugins: [react(), tsconfigPaths()],
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: ['./vitest.setup.ts'],
    include: ['src/**/*.test.{ts,tsx}'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'lcov', 'html'],
      include: ['src/**/*.{ts,tsx}'],
      exclude: [
        'src/**/*.test.{ts,tsx}',
        'src/**/*.d.ts',
        'src/components/ui/**',     // shadcn/ui 제외
        'src/types/**',
        'src/app/main.tsx',
      ],
      thresholds: {
        lines: 70,
        branches: 60,
        functions: 70,
        statements: 70,
      },
    },
    css: false,       // CSS import 무시
  },
});
```

```typescript
// vitest.setup.ts
import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';

// React Testing Library 자동 cleanup
afterEach(() => cleanup());

// MSW 설정
import { server } from './tests/mocks/server';
beforeAll(() => server.listen({ onUnhandledRequest: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());
```

---

## 5. CI 통합

### 5.1 GitHub Actions 워크플로

```yaml
# .github/workflows/ci.yml
name: CI

on:
  pull_request:
    branches: [develop, main]
  push:
    branches: [develop]

jobs:
  # ── Backend ──
  backend-test:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:16-alpine
        env:
          POSTGRES_DB: km_test
          POSTGRES_USER: test
          POSTGRES_PASSWORD: test
        ports: ['5432:5432']
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
      redis:
        image: redis:7-alpine
        ports: ['6379:6379']
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      - uses: gradle/actions/setup-gradle@v4
      - name: Run Unit Tests
        run: ./gradlew test -x :km-gateway:test
      - name: Run Integration Tests
        run: ./gradlew integrationTest -x :km-gateway:integrationTest
        env:
          TEST_DB_URL: jdbc:postgresql://localhost:5432/km_test
          TEST_DB_USERNAME: test
          TEST_DB_PASSWORD: test
      - name: Architecture Tests
        run: ./gradlew :km-cluster:test :km-resource:test :km-auth:test --tests "*ArchitectureTest"
      - name: Upload Coverage
        uses: actions/upload-artifact@v4
        with:
          name: backend-coverage
          path: '**/build/reports/jacoco/'

  backend-quality:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '21', distribution: 'temurin' }
      - uses: gradle/actions/setup-gradle@v4
      - name: Checkstyle
        run: ./gradlew checkstyleMain
      - name: SpotBugs
        run: ./gradlew spotbugsMain

  # ── Frontend ──
  frontend-test:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: km-console
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: npm
          cache-dependency-path: km-console/package-lock.json
      - run: npm ci
      - name: Lint
        run: npm run lint
      - name: Type Check
        run: npx tsc --noEmit
      - name: Unit Tests
        run: npm run test -- --coverage
      - name: Upload Coverage
        uses: actions/upload-artifact@v4
        with:
          name: frontend-coverage
          path: km-console/coverage/

  frontend-e2e:
    runs-on: ubuntu-latest
    needs: [backend-test, frontend-test]
    steps:
      - uses: actions/checkout@v4
      - name: Start Services
        run: docker compose -f deploy/docker-compose.test.yml up -d
      - uses: actions/setup-node@v4
        with: { node-version: '22' }
      - run: npx playwright install --with-deps chromium
        working-directory: km-console
      - name: Run E2E Tests
        run: npx playwright test
        working-directory: km-console
        env:
          E2E_BASE_URL: http://localhost:3000
      - uses: actions/upload-artifact@v4
        if: failure()
        with:
          name: e2e-report
          path: km-console/playwright-report/
```

### 5.2 커버리지 게이트

```
[RULE] PR 머지 조건:
  - 모든 단위/통합 테스트 통과
  - Backend line coverage >= 70%
  - Frontend line coverage >= 70%
  - ArchUnit 아키텍처 테스트 통과
  - Checkstyle/SpotBugs 위반 없음
  - ESLint 에러 없음
  - TypeScript 타입 에러 없음

[RULE] E2E 테스트는 develop 브랜치에서만 실행 (PR에서는 선택적)
```

---

## 6. 테스트 데이터 관리

### 6.1 백엔드 테스트 데이터

```java
// 테스트 픽스처 빌더 패턴
public class ClusterFixtures {

    public static Cluster connected() {
        return Cluster.builder()
            .id(1L)
            .name("prod-01")
            .displayName("Production")
            .type(ClusterType.K8S)
            .connectionType(ClusterConnectionType.DIRECT)
            .status(new ClusterStatus.Connected("v1.29.2", 5, Instant.now()))
            .build();
    }

    public static Cluster disconnected() {
        return Cluster.builder()
            .id(2L)
            .name("dev-01")
            .displayName("Development")
            .type(ClusterType.K8S)
            .status(new ClusterStatus.Disconnected(Instant.now(), "Connection refused"))
            .build();
    }

    public static RegisterClusterCommand validCommand() {
        return new RegisterClusterCommand(
            "test-cluster", "Test", ClusterConnectionType.DIRECT, SAMPLE_KUBECONFIG);
    }

    static final String SAMPLE_KUBECONFIG = """
        apiVersion: v1
        kind: Config
        clusters:
          - cluster:
              server: https://localhost:6443
            name: test
        contexts:
          - context:
              cluster: test
              user: test
            name: test
        current-context: test
        users:
          - name: test
            user:
              token: test-token
        """;
}
```

### 6.2 프론트엔드 테스트 데이터

```typescript
// tests/fixtures/clusters.ts
export const clusterFixtures = {
  connected: {
    id: 1,
    name: 'production',
    displayName: 'Production Cluster',
    type: 'K8S' as const,
    connectionType: 'DIRECT' as const,
    status: 'CONNECTED',
    version: 'v1.29.2',
    nodeCount: 5,
    lastHeartbeatAt: '2026-02-20T10:00:00Z',
    labels: { env: 'production' },
    createdAt: '2026-01-01T00:00:00Z',
  },
  disconnected: {
    id: 2,
    name: 'development',
    displayName: 'Development Cluster',
    type: 'K8S' as const,
    connectionType: 'DIRECT' as const,
    status: 'DISCONNECTED',
    version: 'v1.28.4',
    nodeCount: 3,
    lastHeartbeatAt: '2026-02-20T08:00:00Z',
    labels: { env: 'dev' },
    createdAt: '2026-01-15T00:00:00Z',
  },
} satisfies Record<string, ClusterInfo>;
```

---

## 7. 테스트 체크리스트 요약

### 백엔드 (서비스별)

| 서비스 | 단위 테스트 | 통합 테스트 | K8s Mock | ArchUnit |
|--------|-----------|-----------|----------|----------|
| km-auth | UseCase 서비스, JWT 유틸 | Controller, Repository | - | O |
| km-cluster | UseCase 서비스 | Controller, Repository | 연결 테스트, 노드 조회 | O |
| km-resource | UseCase 서비스 | Controller | 리소스 CRUD, Watch, Exec | O |
| km-workspace | UseCase 서비스 | Controller, Repository | Namespace 생성 | O |
| km-monitor | UseCase 서비스 | Controller, Repository | - | O |
| km-logging | UseCase 서비스 | Controller, Repository | Pod 로그 | O |
| km-devops | UseCase 서비스 | Controller, Repository | Tekton CRD | O |
| km-appstore | UseCase 서비스 | Controller, Repository | Helm 설치 | O |
| km-edge | UseCase 서비스 | Controller, Repository | KubeEdge CRD | O |
| km-notification | UseCase 서비스, 발송 로직 | Controller, Repository | - | O |

### 프론트엔드 (모듈별)

| 모듈 | 단위 테스트 | 컴포넌트 테스트 | E2E |
|------|-----------|-------------|-----|
| lib/utils/ | 모든 함수 | - | - |
| hooks/ | 모든 커스텀 훅 | - | - |
| stores/ | 모든 스토어 | - | - |
| components/shared/ | - | StatusBadge, ResourceTable 등 | - |
| features/auth/ | hooks, api | LoginForm | 로그인/로그아웃 |
| features/cluster/ | hooks, api | ClusterList, ClusterCard | 클러스터 조회 |
| features/workload/ | hooks, api | DeploymentList, PodDetail | 리소스 CRUD |
| features/monitor/ | hooks, api | MetricChart | 대시보드 |
