# Stage 2: Backend Architecture & Standards

> KubeManager 백엔드의 Gradle 멀티모듈 구조, Hexagonal Architecture 표준, 공통 모듈, 에러/로깅/보안 처리, K8s Client 패턴, 서비스 간 통신을 정의합니다.

---

## 1. Gradle 멀티모듈 구조

### 1.1 전체 구조

```
kube-manager/
├── build.gradle.kts                 # Root Build Script (공통 설정)
├── settings.gradle.kts              # 모듈 포함 설정
├── gradle/
│   └── libs.versions.toml           # Version Catalog (의존성 버전 관리)
│
├── km-common/                       # 공통 라이브러리
│   ├── km-common-core/              #   핵심 유틸, 에러, DTO
│   ├── km-common-security/          #   보안 공통 (JWT, Spring Security)
│   ├── km-common-kubernetes/        #   Fabric8 공통 설정/유틸
│   └── km-common-web/              #   REST 공통 (예외 핸들러, 응답 래퍼)
│
├── km-gateway/                      # API Gateway
├── km-auth/                         # 인증/인가
├── km-cluster/                      # 클러스터 관리
├── km-resource/                     # K8s 리소스 CRUD
├── km-workspace/                    # 워크스페이스
├── km-monitor/                      # 모니터링
├── km-logging/                      # 로깅
├── km-devops/                       # CI/CD
├── km-appstore/                     # 앱 스토어
├── km-edge/                         # 엣지 관리
├── km-notification/                 # 알림
│
└── deploy/                          # 배포 설정
    ├── docker/                      #   Dockerfile들
    ├── helm/                        #   Helm 차트
    └── docker-compose.yml           #   로컬 개발용
```

### 1.2 Version Catalog (gradle/libs.versions.toml)

```toml
[versions]
spring-boot = "3.4.3"
spring-cloud = "2024.0.1"
spring-dependency-management = "1.1.7"
fabric8 = "7.5.2"
jjwt = "0.12.6"
mapstruct = "1.6.3"
springdoc = "2.8.4"
testcontainers = "1.20.4"
flyway = "10.22.0"
lombok = "1.18.36"

[libraries]
# Spring Boot Starters
spring-boot-starter-web = { module = "org.springframework.boot:spring-boot-starter-web" }
spring-boot-starter-data-jpa = { module = "org.springframework.boot:spring-boot-starter-data-jpa" }
spring-boot-starter-security = { module = "org.springframework.boot:spring-boot-starter-security" }
spring-boot-starter-actuator = { module = "org.springframework.boot:spring-boot-starter-actuator" }
spring-boot-starter-validation = { module = "org.springframework.boot:spring-boot-starter-validation" }
spring-boot-starter-test = { module = "org.springframework.boot:spring-boot-starter-test" }

# Spring Cloud
spring-cloud-dependencies = { module = "org.springframework.cloud:spring-cloud-dependencies", version.ref = "spring-cloud" }
spring-cloud-starter-gateway = { module = "org.springframework.cloud:spring-cloud-starter-gateway" }

# Fabric8 Kubernetes Client
fabric8-kubernetes-client-bom = { module = "io.fabric8:kubernetes-client-bom", version.ref = "fabric8" }
fabric8-kubernetes-client = { module = "io.fabric8:kubernetes-client" }
fabric8-kubernetes-httpclient-jdk = { module = "io.fabric8:kubernetes-httpclient-jdk" }
fabric8-kubernetes-server-mock = { module = "io.fabric8:kubernetes-server-mock" }

# JWT
jjwt-api = { module = "io.jsonwebtoken:jjwt-api", version.ref = "jjwt" }
jjwt-impl = { module = "io.jsonwebtoken:jjwt-impl", version.ref = "jjwt" }
jjwt-jackson = { module = "io.jsonwebtoken:jjwt-jackson", version.ref = "jjwt" }

# MapStruct
mapstruct = { module = "org.mapstruct:mapstruct", version.ref = "mapstruct" }
mapstruct-processor = { module = "org.mapstruct:mapstruct-processor", version.ref = "mapstruct" }

# Lombok
lombok = { module = "org.projectlombok:lombok", version.ref = "lombok" }

# SpringDoc
springdoc-openapi-starter-webmvc = { module = "org.springdoc:springdoc-openapi-starter-webmvc-ui", version.ref = "springdoc" }

# Flyway
flyway-core = { module = "org.flywaydb:flyway-core", version.ref = "flyway" }
flyway-database-postgresql = { module = "org.flywaydb:flyway-database-postgresql", version.ref = "flyway" }

# Testcontainers
testcontainers-bom = { module = "org.testcontainers:testcontainers-bom", version.ref = "testcontainers" }
testcontainers-junit-jupiter = { module = "org.testcontainers:junit-jupiter" }
testcontainers-postgresql = { module = "org.testcontainers:postgresql" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "spring-boot" }
spring-dependency-management = { id = "io.spring.dependency-management", version.ref = "spring-dependency-management" }
```

### 1.3 settings.gradle.kts

```kotlin
rootProject.name = "kube-manager"

include(
    // 공통 모듈
    "km-common:km-common-core",
    "km-common:km-common-security",
    "km-common:km-common-kubernetes",
    "km-common:km-common-web",

    // 서비스 모듈
    "km-gateway",
    "km-auth",
    "km-cluster",
    "km-resource",
    "km-workspace",
    "km-monitor",
    "km-logging",
    "km-devops",
    "km-appstore",
    "km-edge",
    "km-notification",
)
```

### 1.4 Root build.gradle.kts

```kotlin
plugins {
    java
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
}

allprojects {
    group = "com.kubemanager"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.add("--enable-preview")
        options.encoding = "UTF-8"
    }

    tasks.withType<Test> {
        useJUnitPlatform()
        jvmArgs("--enable-preview")
    }

    // km-common 하위 모듈이 아닌 서비스 모듈에만 Spring Boot 적용
    if (!project.path.startsWith(":km-common")) {
        apply(plugin = "org.springframework.boot")
        apply(plugin = "io.spring.dependency-management")

        the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
            imports {
                mavenBom(libs.spring.cloud.dependencies.get().toString())
                mavenBom(libs.fabric8.kubernetes.client.bom.get().toString())
                mavenBom(libs.testcontainers.bom.get().toString())
            }
        }
    } else {
        // km-common 모듈은 라이브러리 (bootJar 불필요)
        apply(plugin = "java-library")
        apply(plugin = "io.spring.dependency-management")

        the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
            imports {
                mavenBom(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)
                mavenBom(libs.fabric8.kubernetes.client.bom.get().toString())
                mavenBom(libs.testcontainers.bom.get().toString())
            }
        }
    }

    dependencies {
        compileOnly(libs.lombok)
        annotationProcessor(libs.lombok)
        annotationProcessor(libs.mapstruct.processor)

        testCompileOnly(libs.lombok)
        testAnnotationProcessor(libs.lombok)

        testImplementation(libs.spring.boot.starter.test)
    }
}
```

### 1.5 서비스 모듈 build.gradle.kts 예시 (km-cluster)

```kotlin
// km-cluster/build.gradle.kts
dependencies {
    implementation(project(":km-common:km-common-core"))
    implementation(project(":km-common:km-common-security"))
    implementation(project(":km-common:km-common-web"))
    implementation(project(":km-common:km-common-kubernetes"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.fabric8.kubernetes.client)
    implementation(libs.fabric8.kubernetes.httpclient.jdk)
    implementation(libs.mapstruct)
    implementation(libs.flyway.core)
    implementation(libs.flyway.database.postgresql)

    runtimeOnly("org.postgresql:postgresql")

    testImplementation(libs.fabric8.kubernetes.server.mock)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.postgresql)
}
```

### 1.6 모듈 의존성 맵

```
km-common-core          ← 모든 모듈이 의존
km-common-security      ← km-gateway, km-auth, 각 서비스 모듈
km-common-kubernetes    ← km-cluster, km-resource, km-monitor, km-edge 등
km-common-web           ← 각 서비스 모듈 (REST 제공하는 모듈)

km-gateway              ← km-common-core, km-common-security
km-auth                 ← km-common-core, km-common-security, km-common-web
km-cluster              ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-resource             ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-workspace            ← km-common-core, km-common-security, km-common-web
km-monitor              ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-logging              ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-devops               ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-appstore             ← km-common-core, km-common-security, km-common-web
km-edge                 ← km-common-core, km-common-security, km-common-web, km-common-kubernetes
km-notification         ← km-common-core, km-common-security, km-common-web
```

---

## 2. 공통 모듈 (km-common) 상세 설계

### 2.1 km-common-core

핵심 유틸리티, 공통 도메인 모델, 에러 처리 기반.

```
km-common-core/
└── src/main/java/com/kubemanager/common/core/
    ├── dto/
    │   ├── PageRequest.java              # 공통 페이징 요청
    │   ├── PageResponse.java             # 공통 페이징 응답
    │   ├── ApiResponse.java              # 표준 API 응답 래퍼
    │   └── ErrorResponse.java            # 표준 에러 응답
    ├── exception/
    │   ├── KmException.java              # 최상위 커스텀 예외
    │   ├── KmErrorCode.java              # 에러 코드 인터페이스
    │   ├── CommonErrorCode.java          # 공통 에러 코드 enum
    │   ├── NotFoundException.java        # 404
    │   ├── ConflictException.java        # 409
    │   ├── ValidationException.java      # 400
    │   ├── ForbiddenException.java       # 403
    │   └── UnauthorizedException.java    # 401
    ├── event/
    │   ├── DomainEvent.java              # 도메인 이벤트 기반 클래스
    │   └── DomainEventPublisher.java     # 이벤트 발행 인터페이스
    ├── util/
    │   ├── JsonUtils.java                # Jackson 유틸
    │   ├── DateTimeUtils.java            # 날짜/시간 유틸 (UTC 기준)
    │   ├── IdGenerator.java              # ULID/UUID 생성기
    │   └── MaskingUtils.java             # 민감 데이터 마스킹
    └── constant/
        ├── Headers.java                  # HTTP 헤더 상수
        └── Profiles.java                 # Spring Profile 상수
```

#### 핵심 클래스 설계

```java
// ── ApiResponse: 표준 성공 응답 ──
public record ApiResponse<T>(
    T data,
    Meta meta
) {
    public record Meta(
        String requestId,
        Instant timestamp
    ) {}

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, new Meta(
            MDC.get("requestId"),
            Instant.now()
        ));
    }

    public static <T> ApiResponse<PageResponse<T>> ofPage(PageResponse<T> page) {
        return of(page);
    }
}

// ── PageRequest: 공통 페이징 요청 ──
public record PageRequest(
    @Min(1) int page,
    @Min(1) @Max(100) int size,
    String sort,        // "name,asc" 형식
    String search       // 전문 검색어 (선택)
) {
    public PageRequest {
        if (page <= 0) page = 1;
        if (size <= 0) size = 20;
    }

    public org.springframework.data.domain.PageRequest toSpringPageable() {
        // sort 파싱 → Spring Pageable 변환
    }
}

// ── PageResponse: 공통 페이징 응답 ──
public record PageResponse<T>(
    List<T> items,
    int page,
    int size,
    long totalItems,
    int totalPages,
    boolean hasNext,
    boolean hasPrevious
) {
    public static <T> PageResponse<T> from(Page<T> springPage) {
        return new PageResponse<>(
            springPage.getContent(),
            springPage.getNumber() + 1,
            springPage.getSize(),
            springPage.getTotalElements(),
            springPage.getTotalPages(),
            springPage.hasNext(),
            springPage.hasPrevious()
        );
    }
}

// ── KmException: 최상위 커스텀 예외 ──
public class KmException extends RuntimeException {
    private final KmErrorCode errorCode;
    private final Object[] args;   // 메시지 파라미터

    public KmException(KmErrorCode errorCode, Object... args) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.args = args;
    }

    public int getHttpStatus() {
        return errorCode.getHttpStatus();
    }

    public String getCode() {
        return errorCode.getCode();
    }
}

// ── KmErrorCode: 에러 코드 인터페이스 ──
public interface KmErrorCode {
    String getCode();       // "KM-CLU-K001"
    int getHttpStatus();    // 502
    String getMessage();    // "K8s API 서버 연결 실패"
}

// ── CommonErrorCode: 공통 에러 코드 ──
public enum CommonErrorCode implements KmErrorCode {
    UNAUTHORIZED          ("KM-CMN-A001", 401, "인증 토큰이 없습니다."),
    TOKEN_EXPIRED         ("KM-CMN-A002", 401, "인증 토큰이 만료되었습니다."),
    TOKEN_INVALID         ("KM-CMN-A003", 401, "유효하지 않은 인증 토큰입니다."),
    FORBIDDEN             ("KM-CMN-P001", 403, "권한이 부족합니다."),
    VALIDATION_FAILED     ("KM-CMN-V001", 400, "요청 데이터 검증에 실패했습니다."),
    REQUIRED_PARAM_MISSING("KM-CMN-V002", 400, "필수 파라미터가 누락되었습니다."),
    NOT_FOUND             ("KM-CMN-N001", 404, "요청한 리소스를 찾을 수 없습니다."),
    CONFLICT              ("KM-CMN-C001", 409, "리소스가 이미 존재합니다."),
    INTERNAL_ERROR        ("KM-CMN-S001", 500, "내부 서버 오류가 발생했습니다."),
    SERVICE_UNAVAILABLE   ("KM-CMN-S002", 503, "서비스를 일시적으로 사용할 수 없습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;

    // constructor, getters...
}
```

### 2.2 km-common-web

REST API 공통 설정: 예외 핸들러, 응답 래퍼, 요청 로깅.

```
km-common-web/
└── src/main/java/com/kubemanager/common/web/
    ├── advice/
    │   └── GlobalExceptionHandler.java   # @RestControllerAdvice
    ├── filter/
    │   ├── RequestIdFilter.java          # X-Request-Id 생성/전파
    │   ├── RequestLoggingFilter.java     # 요청/응답 로깅
    │   └── UserContextFilter.java        # 사용자 컨텍스트 추출
    ├── context/
    │   └── UserContext.java              # 현재 요청 사용자 정보
    ├── validation/
    │   └── ValidationGroups.java         # 검증 그룹 (Create, Update)
    └── config/
        ├── WebMvcConfig.java             # MVC 설정
        ├── JacksonConfig.java            # JSON 직렬화 설정
        └── CorsConfig.java              # CORS 설정
```

#### GlobalExceptionHandler

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(KmException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleKmException(
            KmException ex, HttpServletRequest request) {
        log.warn("Business exception: {} - {}", ex.getCode(), ex.getMessage());
        return buildErrorResponse(ex.getHttpStatus(), ex.getCode(),
            ex.getMessage(), null, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> new ValidationError(e.getField(), e.getDefaultMessage(),
                e.getRejectedValue()))
            .toList();
        return buildErrorResponse(400, "KM-CMN-V001",
            "요청 데이터 검증에 실패했습니다.", errors, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error", ex);
        return buildErrorResponse(500, "KM-CMN-S001",
            "내부 서버 오류가 발생했습니다.", null, request);
    }

    private ResponseEntity<ApiResponse<ErrorResponse>> buildErrorResponse(
            int status, String code, String message,
            List<ValidationError> validationErrors, HttpServletRequest request) {
        var error = new ErrorResponse(code, message, null,
            Instant.now(), MDC.get("traceId"), request.getRequestURI(),
            validationErrors);
        return ResponseEntity.status(status).body(ApiResponse.of(error));
    }
}
```

#### UserContext

```java
// 현재 요청의 사용자 정보 (Gateway에서 전파된 헤더 기반)
public record UserContext(
    String userId,
    String username,
    List<String> roles
) {
    private static final ScopedValue<UserContext> CURRENT = ScopedValue.newInstance();

    // Java 21 ScopedValue 기반 (Virtual Thread 안전)
    public static UserContext current() {
        return CURRENT.get();
    }

    public static void run(UserContext ctx, Runnable action) {
        ScopedValue.where(CURRENT, ctx).run(action);
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean isPlatformAdmin() {
        return hasRole("PLATFORM_ADMIN");
    }
}
```

### 2.3 km-common-security

JWT 처리, Spring Security 공통 설정.

```
km-common-security/
└── src/main/java/com/kubemanager/common/security/
    ├── jwt/
    │   ├── JwtTokenProvider.java         # JWT 생성/검증/파싱
    │   ├── JwtProperties.java            # JWT 설정 프로퍼티
    │   └── JwtClaims.java                # JWT 클레임 레코드
    ├── config/
    │   └── SecurityAutoConfiguration.java # 공통 Security 설정
    └── rbac/
        ├── PlatformRole.java             # 플랫폼 역할 enum
        ├── RequireRole.java              # 커스텀 권한 체크 어노테이션
        └── RoleCheckAspect.java          # AOP 기반 권한 체크
```

#### JWT Token Provider

```java
@Component
public class JwtTokenProvider {
    private final JwtProperties props;
    private final SecretKey key;

    public JwtTokenProvider(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(
            Decoders.BASE64.decode(props.secret()));
    }

    public String generateAccessToken(JwtClaims claims) {
        return Jwts.builder()
            .subject(claims.userId())
            .claim("username", claims.username())
            .claim("roles", claims.roles())
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(Instant.now()
                .plusSeconds(props.accessExpiration())))
            .signWith(key)
            .compact();
    }

    public String generateRefreshToken(String userId) {
        return Jwts.builder()
            .subject(userId)
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(Instant.now()
                .plusSeconds(props.refreshExpiration())))
            .signWith(key)
            .compact();
    }

    public JwtClaims parseToken(String token) {
        var claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
        return new JwtClaims(
            claims.getSubject(),
            claims.get("username", String.class),
            claims.get("roles", List.class)
        );
    }
}

public record JwtClaims(String userId, String username, List<String> roles) {}

@ConfigurationProperties(prefix = "km.auth.jwt")
public record JwtProperties(
    String secret,
    long accessExpiration,      // 초 단위 (기본: 3600)
    long refreshExpiration      // 초 단위 (기본: 604800)
) {}
```

#### 커스텀 권한 체크 어노테이션

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    PlatformRole[] value();
}

public enum PlatformRole {
    PLATFORM_ADMIN,
    CLUSTER_ADMIN,
    WORKSPACE_ADMIN,
    WORKSPACE_MEMBER,
    WORKSPACE_VIEWER
}

@Aspect
@Component
public class RoleCheckAspect {
    @Before("@annotation(requireRole)")
    public void checkRole(RequireRole requireRole) {
        var user = UserContext.current();
        var required = Set.of(requireRole.value());
        boolean hasRole = user.roles().stream()
            .map(PlatformRole::valueOf)
            .anyMatch(required::contains);
        if (!hasRole) {
            throw new KmException(CommonErrorCode.FORBIDDEN);
        }
    }
}

// 사용 예시
@PostMapping("/clusters")
@RequireRole(PlatformRole.PLATFORM_ADMIN)
public ApiResponse<ClusterInfo> registerCluster(@RequestBody RegisterClusterRequest req) {
    // ...
}
```

### 2.4 km-common-kubernetes

Fabric8 K8s 클라이언트 공통 설정, 멀티클러스터 관리, Watch 유틸.

```
km-common-kubernetes/
└── src/main/java/com/kubemanager/common/kubernetes/
    ├── client/
    │   ├── ClusterClientFactory.java     # 클러스터별 KubernetesClient 생성
    │   ├── ClusterClientRegistry.java    # 클러스터별 Client 관리 레지스트리
    │   └── KubernetesClientProperties.java
    ├── informer/
    │   ├── InformerManager.java          # SharedIndexInformer 라이프사이클 관리
    │   └── InformerEventBus.java         # Informer 이벤트 → 내부 이벤트 변환
    ├── exec/
    │   └── PodExecHandler.java           # Pod exec WebSocket 핸들러
    ├── impersonation/
    │   └── ImpersonationHelper.java      # K8s User Impersonation 유틸
    ├── exception/
    │   ├── KubernetesErrorCode.java      # K8s 관련 에러 코드
    │   └── KubernetesExceptionMapper.java # Fabric8 예외 → KmException 매핑
    └── util/
        ├── ResourceFormatter.java        # K8s 리소스 → DTO 변환 유틸
        └── LabelSelectorParser.java      # 라벨 셀렉터 파싱
```

#### ClusterClientRegistry

```java
@Component
@Slf4j
public class ClusterClientRegistry {

    private final ConcurrentHashMap<String, ManagedCluster> registry =
        new ConcurrentHashMap<>();
    private final ClusterClientFactory factory;

    public record ManagedCluster(
        String clusterId,
        KubernetesClient client,
        ClusterConnectionType connectionType,
        Instant registeredAt,
        AtomicReference<ClusterHealthStatus> health
    ) implements AutoCloseable {
        @Override
        public void close() {
            client.close();
        }
    }

    /**
     * 클러스터를 레지스트리에 등록하고 KubernetesClient를 생성합니다.
     */
    public ManagedCluster register(String clusterId, String kubeConfig,
            ClusterConnectionType connectionType) {
        if (registry.containsKey(clusterId)) {
            throw new KmException(ClusterErrorCode.CLUSTER_ALREADY_REGISTERED);
        }
        var client = factory.create(kubeConfig);
        var managed = new ManagedCluster(
            clusterId, client, connectionType,
            Instant.now(), new AtomicReference<>(ClusterHealthStatus.UNKNOWN)
        );
        registry.put(clusterId, managed);
        log.info("Cluster registered: {}", clusterId);
        return managed;
    }

    /**
     * 클러스터를 레지스트리에서 제거하고 Client를 정리합니다.
     */
    public void deregister(String clusterId) {
        var managed = registry.remove(clusterId);
        if (managed != null) {
            managed.close();
            log.info("Cluster deregistered: {}", clusterId);
        }
    }

    /**
     * 특정 클러스터의 KubernetesClient를 반환합니다.
     */
    public KubernetesClient getClient(String clusterId) {
        var managed = registry.get(clusterId);
        if (managed == null) {
            throw new KmException(ClusterErrorCode.CLUSTER_NOT_FOUND);
        }
        return managed.client();
    }

    /**
     * 모든 등록된 클러스터에 대해 병렬로 작업을 실행합니다.
     * Virtual Threads 활용으로 수십 개 클러스터도 효율적으로 처리.
     */
    public <T> Map<String, T> fanOutToAll(Function<KubernetesClient, T> operation) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = registry.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> executor.submit(() ->
                        operation.apply(entry.getValue().client()))
                ));

            return futures.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> {
                        try {
                            return entry.getValue().get(30, TimeUnit.SECONDS);
                        } catch (Exception e) {
                            throw new KmException(
                                ClusterErrorCode.CLUSTER_OPERATION_FAILED, entry.getKey());
                        }
                    }
                ));
        }
    }

    public Set<String> getRegisteredClusterIds() {
        return Set.copyOf(registry.keySet());
    }
}
```

#### ClusterClientFactory

```java
@Component
public class ClusterClientFactory {

    /**
     * kubeconfig 문자열로부터 KubernetesClient를 생성합니다.
     * JDK HttpClient 백엔드를 사용하여 Virtual Thread 호환.
     */
    public KubernetesClient create(String kubeConfigYaml) {
        Config config = Config.fromKubeconfig(kubeConfigYaml);
        config.setRequestTimeout(30_000);
        config.setConnectionTimeout(10_000);

        return new KubernetesClientBuilder()
            .withConfig(config)
            .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
            .build();
    }

    /**
     * 클러스터 내부에서 실행 중일 때 InCluster 설정으로 생성합니다.
     */
    public KubernetesClient createInCluster() {
        return new KubernetesClientBuilder()
            .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
            .build();
    }
}
```

#### KubernetesExceptionMapper

```java
@Component
public class KubernetesExceptionMapper {

    /**
     * Fabric8 KubernetesClientException → KmException 변환.
     */
    public KmException map(KubernetesClientException ex) {
        return switch (ex.getStatus().getCode()) {
            case 401 -> new KmException(KubernetesErrorCode.K8S_AUTH_FAILED);
            case 403 -> new KmException(KubernetesErrorCode.K8S_RBAC_DENIED);
            case 404 -> new KmException(KubernetesErrorCode.K8S_RESOURCE_NOT_FOUND);
            case 409 -> new KmException(KubernetesErrorCode.K8S_RESOURCE_CONFLICT);
            case 422 -> new KmException(KubernetesErrorCode.K8S_VALIDATION_FAILED);
            default  -> new KmException(KubernetesErrorCode.K8S_API_ERROR);
        };
    }
}
```

---

## 3. Hexagonal Architecture 패키지 구조 표준

### 3.1 각 서비스 모듈의 표준 패키지 구조

```
km-{service}/
└── src/
    ├── main/
    │   ├── java/com/kubemanager/{service}/
    │   │   │
    │   │   ├── adapter/                    # [외부 세계와의 인터페이스]
    │   │   │   ├── in/                     #   인바운드 어댑터 (외부 → 앱)
    │   │   │   │   ├── rest/               #     REST Controllers
    │   │   │   │   │   ├── ClusterController.java
    │   │   │   │   │   ├── dto/            #     Request/Response DTO
    │   │   │   │   │   │   ├── RegisterClusterRequest.java
    │   │   │   │   │   │   └── ClusterResponse.java
    │   │   │   │   │   └── mapper/         #     DTO ↔ Domain 매퍼
    │   │   │   │   │       └── ClusterDtoMapper.java
    │   │   │   │   ├── sse/                #     SSE Endpoints
    │   │   │   │   │   └── ClusterEventSseController.java
    │   │   │   │   └── ws/                 #     WebSocket Endpoints
    │   │   │   │       └── PodExecWebSocketHandler.java
    │   │   │   │
    │   │   │   └── out/                    #   아웃바운드 어댑터 (앱 → 외부)
    │   │   │       ├── persistence/        #     DB 접근
    │   │   │       │   ├── entity/         #       JPA Entity
    │   │   │       │   │   └── ClusterEntity.java
    │   │   │       │   ├── repository/     #       Spring Data Repository
    │   │   │       │   │   └── ClusterJpaRepository.java
    │   │   │       │   └── adapter/        #       Port 구현체
    │   │   │       │       └── ClusterPersistenceAdapter.java
    │   │   │       ├── kubernetes/         #     K8s API 접근
    │   │   │       │   └── ClusterKubernetesAdapter.java
    │   │   │       ├── messaging/          #     메시지 발행/구독
    │   │   │       │   └── ClusterEventPublisher.java
    │   │   │       └── client/             #     다른 서비스 호출
    │   │   │           └── AuthServiceClient.java
    │   │   │
    │   │   ├── application/                # [애플리케이션 계층]
    │   │   │   ├── port/                   #   포트 인터페이스
    │   │   │   │   ├── in/                 #     인바운드 포트 (유스케이스)
    │   │   │   │   │   ├── RegisterClusterUseCase.java
    │   │   │   │   │   ├── GetClusterUseCase.java
    │   │   │   │   │   └── DeleteClusterUseCase.java
    │   │   │   │   └── out/                #     아웃바운드 포트 (인프라 인터페이스)
    │   │   │   │       ├── ClusterPersistencePort.java
    │   │   │   │       ├── ClusterKubernetesPort.java
    │   │   │   │       └── ClusterEventPort.java
    │   │   │   └── service/                #   유스케이스 구현
    │   │   │       ├── RegisterClusterService.java
    │   │   │       ├── GetClusterService.java
    │   │   │       └── DeleteClusterService.java
    │   │   │
    │   │   ├── domain/                     # [도메인 계층 - 순수 비즈니스 로직]
    │   │   │   ├── model/                  #   도메인 엔티티/값 객체
    │   │   │   │   ├── Cluster.java
    │   │   │   │   ├── ClusterState.java   #   sealed interface
    │   │   │   │   ├── ClusterConnectionType.java
    │   │   │   │   └── ClusterHealthStatus.java
    │   │   │   ├── event/                  #   도메인 이벤트
    │   │   │   │   ├── ClusterRegistered.java
    │   │   │   │   └── ClusterDeleted.java
    │   │   │   └── exception/              #   도메인 예외
    │   │   │       └── ClusterErrorCode.java
    │   │   │
    │   │   └── config/                     # [스프링 설정]
    │   │       ├── ClusterModuleConfig.java
    │   │       └── ClusterProperties.java
    │   │
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/               # Flyway 마이그레이션
    │           └── V1__init_cluster.sql
    │
    └── test/
        ├── java/com/kubemanager/{service}/
        │   ├── adapter/
        │   │   ├── in/rest/                # Controller 통합 테스트
        │   │   └── out/persistence/        # Repository 통합 테스트
        │   ├── application/service/        # 서비스 단위 테스트
        │   └── architecture/               # ArchUnit 아키텍처 테스트
        │       └── HexagonalArchitectureTest.java
        └── resources/
            └── application-test.yml
```

### 3.2 계층 간 의존성 규칙

```
                    ┌─────────────────────────┐
                    │       adapter/in         │  ← 외부 요청 진입점
                    │  (REST, SSE, WebSocket)  │
                    └───────────┬─────────────┘
                                │ 호출
                    ┌───────────▼─────────────┐
                    │     application/port/in   │  ← 유스케이스 인터페이스
                    │      (Use Cases)          │
                    └───────────┬─────────────┘
                                │ 구현
                    ┌───────────▼─────────────┐
                    │    application/service    │  ← 유스케이스 구현
                    │   (비즈니스 오케스트레이션)  │
                    └──┬──────────────────┬───┘
                       │ 사용             │ 사용
          ┌────────────▼──┐     ┌────────▼────────────┐
          │   domain/     │     │ application/port/out │  ← 아웃바운드 포트
          │   model/      │     │  (인프라 인터페이스)   │
          │  (순수 도메인) │     └────────┬────────────┘
          └───────────────┘              │ 구현
                              ┌──────────▼──────────┐
                              │     adapter/out      │  ← 외부 시스템 접근
                              │ (DB, K8s, Messaging) │
                              └─────────────────────┘
```

#### 의존성 규칙 (ArchUnit으로 강제)

```java
@AnalyzeClasses(packages = "com.kubemanager")
class HexagonalArchitectureTest {

    // domain은 어떤 외부 계층에도 의존하지 않음
    @ArchTest
    static final ArchRule domain_should_not_depend_on_other_layers =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..adapter..", "..application..", "..config..");

    // application은 adapter에 의존하지 않음
    @ArchTest
    static final ArchRule application_should_not_depend_on_adapters =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");

    // adapter.in은 adapter.out에 의존하지 않음 (반대도 마찬가지)
    @ArchTest
    static final ArchRule inbound_adapters_should_not_depend_on_outbound =
        noClasses().that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter.out..");
}
```

### 3.3 유스케이스 구현 패턴

```java
// ── 인바운드 포트 (유스케이스 인터페이스) ──
public interface RegisterClusterUseCase {
    ClusterInfo execute(RegisterClusterCommand command);
}

// 커맨드 객체 (Record로 불변)
public record RegisterClusterCommand(
    String name,
    String displayName,
    ClusterConnectionType connectionType,
    String kubeConfig
) {}

// ── 유스케이스 구현 ──
@Service
@RequiredArgsConstructor
@Transactional
public class RegisterClusterService implements RegisterClusterUseCase {

    private final ClusterPersistencePort persistencePort;
    private final ClusterKubernetesPort kubernetesPort;
    private final ClusterEventPort eventPort;

    @Override
    public ClusterInfo execute(RegisterClusterCommand command) {
        // 1. 중복 검사
        if (persistencePort.existsByName(command.name())) {
            throw new KmException(ClusterErrorCode.CLUSTER_NAME_DUPLICATED);
        }

        // 2. K8s 연결 테스트
        var k8sInfo = kubernetesPort.testConnection(command.kubeConfig());

        // 3. 도메인 객체 생성
        var cluster = Cluster.create(
            command.name(),
            command.displayName(),
            command.connectionType(),
            command.kubeConfig(),
            k8sInfo.version(),
            k8sInfo.nodeCount()
        );

        // 4. 저장
        var saved = persistencePort.save(cluster);

        // 5. 이벤트 발행
        eventPort.publish(new ClusterRegistered(
            saved.id(), saved.name(), Instant.now()
        ));

        return ClusterInfo.from(saved);
    }
}

// ── 아웃바운드 포트 (인프라 인터페이스) ──
public interface ClusterPersistencePort {
    Cluster save(Cluster cluster);
    Optional<Cluster> findById(Long id);
    boolean existsByName(String name);
    void deleteById(Long id);
    Page<Cluster> findAll(Pageable pageable);
}

public interface ClusterKubernetesPort {
    KubernetesConnectionInfo testConnection(String kubeConfig);
    void registerClient(String clusterId, String kubeConfig);
    void deregisterClient(String clusterId);
}

// ── 아웃바운드 어댑터 (구현체) ──
@Component
@RequiredArgsConstructor
public class ClusterPersistenceAdapter implements ClusterPersistencePort {

    private final ClusterJpaRepository jpaRepository;
    private final ClusterEntityMapper mapper;

    @Override
    public Cluster save(Cluster cluster) {
        var entity = mapper.toEntity(cluster);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Cluster> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    // ...
}
```

---

## 4. 에러 처리 표준

### 4.1 예외 계층 구조

```
RuntimeException
└── KmException (모든 비즈니스 예외의 부모)
    ├── NotFoundException        (404)
    ├── ConflictException        (409)
    ├── ValidationException      (400)
    ├── UnauthorizedException    (401)
    └── ForbiddenException       (403)

KubernetesClientException (Fabric8)
└── KubernetesExceptionMapper → KmException으로 변환
```

### 4.2 서비스별 에러 코드 정의 패턴

```java
// 각 서비스는 자체 ErrorCode enum을 정의
public enum ClusterErrorCode implements KmErrorCode {
    CLUSTER_NOT_FOUND        ("KM-CLU-N001", 404, "클러스터를 찾을 수 없습니다."),
    CLUSTER_NAME_DUPLICATED  ("KM-CLU-C001", 409, "클러스터 이름이 이미 존재합니다."),
    K8S_CONNECTION_FAILED    ("KM-CLU-K001", 502, "K8s API 서버 연결 실패"),
    K8S_AUTH_FAILED          ("KM-CLU-K002", 502, "K8s API 인증 실패"),
    K8S_TIMEOUT              ("KM-CLU-K003", 504, "K8s API 타임아웃"),
    INVALID_KUBECONFIG       ("KM-CLU-V001", 400, "잘못된 kubeconfig 형식");

    private final String code;
    private final int httpStatus;
    private final String message;
    // ...
}
```

---

## 5. 로깅 표준

### 5.1 Spring Boot 로깅 설정

```yaml
# application.yml
logging:
  level:
    root: INFO
    com.kubemanager: DEBUG
    io.fabric8.kubernetes: WARN
    org.springframework.web: INFO
  pattern:
    console: "%d{ISO8601} [%thread] %-5level %logger{36} - %msg%n"

# JSON 로깅 (프로덕션)
# application-prod.yml
logging:
  config: classpath:logback-json.xml
```

### 5.2 구조화된 로깅 패턴

```java
// MDC로 컨텍스트 전파 (RequestIdFilter에서 설정)
@Slf4j
@Service
public class RegisterClusterService {

    public ClusterInfo execute(RegisterClusterCommand command) {
        log.info("Registering cluster: name={}, connectionType={}",
            command.name(), command.connectionType());
        try {
            // ... 로직
            log.info("Cluster registered: id={}, name={}",
                saved.id(), saved.name());
            return result;
        } catch (KubernetesClientException e) {
            log.error("K8s connection failed for cluster {}: {}",
                command.name(), e.getMessage());
            throw kubernetesExceptionMapper.map(e);
        }
    }
}

// 규칙:
// - INFO: 주요 비즈니스 이벤트 (등록, 삭제, 상태 변경)
// - DEBUG: 상세 처리 과정
// - WARN: 재시도, 성능 저하
// - ERROR: 처리 불가능한 오류 (스택 트레이스 포함)
// - 민감 데이터 절대 로깅 금지 (kubeconfig, token, password)
```

---

## 6. 서비스 간 통신 표준

### 6.1 동기 통신 (REST)

서비스 간 동기 호출은 **Spring Cloud OpenFeign** 또는 **RestClient** 사용.

```java
// RestClient 기반 (Spring Boot 3.4+)
@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(RestClient.Builder builder,
            @Value("${km.services.auth.url}") String authUrl) {
        this.restClient = builder.baseUrl(authUrl).build();
    }

    public UserInfo getUserById(String userId) {
        return restClient.get()
            .uri("/api/v1/users/{userId}", userId)
            .retrieve()
            .body(UserInfo.class);
    }
}
```

### 6.2 비동기 통신 (이벤트)

서비스 간 비동기 통신은 **Spring Application Events** (단일 JVM) 또는 **Kafka** (분산).

```java
// 이벤트 발행 (km-cluster)
@Component
@RequiredArgsConstructor
public class ClusterEventPublisherAdapter implements ClusterEventPort {

    private final ApplicationEventPublisher springPublisher;
    private final KafkaTemplate<String, Object> kafkaTemplate; // 분산 환경

    @Override
    public void publish(ClusterRegistered event) {
        // 로컬 이벤트 (동일 JVM 내 구독자에게)
        springPublisher.publishEvent(event);

        // Kafka 이벤트 (다른 서비스에게)
        kafkaTemplate.send("cluster-events", event.clusterId(), event);
    }
}

// 이벤트 구독 (km-monitor)
@Component
public class ClusterEventListener {

    @KafkaListener(topics = "cluster-events", groupId = "km-monitor")
    public void onClusterEvent(ClusterRegistered event) {
        // 클러스터 등록 시 모니터링 설정 시작
    }
}
```

### 6.3 이벤트 토픽 네이밍

```
{domain}-events      # CRUD / 상태 변경 이벤트
{domain}-alerts      # 알림 이벤트
{domain}-commands    # 명령 메시지

규칙:
- {domain}은 서비스명에서 km- 접두사를 제거한 값 (km-cluster → cluster)
- 일반 이벤트는 -events, 알림 계열은 -alerts 접미사 사용
- 명령 메시지(요청/지시)는 -commands 접미사 사용

전체 토픽 목록:
auth-events             # 로그인/로그아웃/역할변경
cluster-events          # 클러스터 등록/삭제/상태변경
resource-events         # K8s 리소스 CRUD
workspace-events        # 워크스페이스 생성/삭제/멤버 변경
monitor-alerts          # 알림 발생/해소
devops-events           # 파이프라인 실행/완료, Webhook 수신
appstore-events         # 앱 설치/업그레이드/삭제
edge-events             # 엣지 노드/디바이스 상태 변경
```

### 6.4 이벤트 메시지 표준 포맷

```java
public record IntegrationEvent(
    String eventId,          // ULID
    String eventType,        // "ClusterRegistered"
    String source,           // "km-cluster"
    Instant timestamp,
    String correlationId,    // 요청 추적 ID
    Object payload           // 실제 데이터
) {}
```

---

## 7. 데이터 매핑 표준

### 7.1 MapStruct 기반 매핑

계층 간 객체 변환은 **MapStruct**를 사용합니다.

```java
// Domain ↔ Entity 매핑
@Mapper(componentModel = "spring")
public interface ClusterEntityMapper {
    ClusterEntity toEntity(Cluster domain);
    Cluster toDomain(ClusterEntity entity);
}

// Domain ↔ DTO 매핑
@Mapper(componentModel = "spring")
public interface ClusterDtoMapper {
    ClusterResponse toResponse(ClusterInfo info);
    RegisterClusterCommand toCommand(RegisterClusterRequest request);
}
```

### 7.2 매핑 레이어 규칙

```
Request DTO  →[DtoMapper]→  Command/Query  →[Service]→  Domain Model
Domain Model →[EntityMapper]→  JPA Entity  →[Repository]→  DB
Domain Model →[DtoMapper]→  Response DTO   →[Controller]→  Client

규칙:
- Controller: Request DTO → Command 변환만 수행
- Service: Domain Model로만 작업
- Adapter: Domain ↔ Infrastructure 변환
- 중첩 매핑은 MapStruct가 자동 처리
```

---

## 8. 트랜잭션 관리 표준

```java
// [규칙 1] @Transactional은 Service(UseCase) 레벨에서만 선언
@Service
@Transactional(readOnly = true)  // 클래스 레벨: 기본 읽기 전용
public class GetClusterService implements GetClusterUseCase {

    @Override
    public ClusterInfo execute(Long clusterId) {
        // readOnly = true 적용됨
    }
}

@Service
@Transactional  // 쓰기 작업이 주인 서비스
public class RegisterClusterService implements RegisterClusterUseCase {

    @Override
    public ClusterInfo execute(RegisterClusterCommand command) {
        // 쓰기 트랜잭션
    }
}

// [규칙 2] K8s API 호출은 트랜잭션 바깥에서 수행
// DB 트랜잭션 안에서 외부 API 호출 금지 (타임아웃 시 DB 커넥션 점유)

// [규칙 3] 이벤트 발행은 @TransactionalEventListener 사용
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void onClusterRegistered(ClusterRegistered event) {
    kafkaTemplate.send("cluster-events", event);
}
```

---

## 9. Dockerfile 표준

```dockerfile
# 멀티 스테이지 빌드
FROM eclipse-temurin:21-jre-alpine AS runtime

# 보안: non-root 사용자
RUN addgroup -S km && adduser -S km -G km
USER km

WORKDIR /app

# Spring Boot layered jar
COPY --from=build /app/km-cluster/build/libs/km-cluster-*.jar app.jar

# JVM 최적화 (컨테이너 환경)
ENV JAVA_OPTS="\
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseZGC \
  -XX:+ZGenerational \
  --enable-preview"

EXPOSE 8082

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
```

---

## 10. Health Check & Actuator 표준

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  endpoint:
    health:
      show-details: when-authorized
      probes:
        enabled: true    # K8s liveness/readiness probes
  health:
    kubernetes:
      enabled: false     # 자체 K8s 헬스체크 사용
  metrics:
    tags:
      application: ${spring.application.name}

# K8s Probe 설정
# liveness:  /actuator/health/liveness
# readiness: /actuator/health/readiness
# startup:   /actuator/health/readiness (initialDelaySeconds: 30)
```

### 커스텀 Health Indicator

```java
@Component
public class KubernetesHealthIndicator implements HealthIndicator {

    private final ClusterClientRegistry registry;

    @Override
    public Health health() {
        var healthyCount = 0;
        var totalCount = registry.getRegisteredClusterIds().size();

        for (String id : registry.getRegisteredClusterIds()) {
            try {
                registry.getClient(id).getKubernetesVersion();
                healthyCount++;
            } catch (Exception e) {
                // 개별 클러스터 실패는 degraded
            }
        }

        if (healthyCount == totalCount) return Health.up().build();
        if (healthyCount > 0) return Health.status("DEGRADED")
            .withDetail("healthy", healthyCount)
            .withDetail("total", totalCount)
            .build();
        return Health.down().build();
    }
}
```
