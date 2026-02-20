# Stage 3: Frontend Architecture & Standards

> KubeManager 프론트엔드(km-console)의 프로젝트 구조, 컴포넌트 아키텍처, 상태 관리, API 클라이언트, 라우팅, 디자인 시스템, 실시간 통신, 성능 최적화 표준을 정의합니다.

---

## 1. 프로젝트 구조

### 1.1 전체 디렉토리 구조

```
km-console/
├── public/
│   ├── favicon.ico
│   └── locales/                    # i18n 번역 파일
│       ├── ko/
│       │   └── translation.json
│       └── en/
│           └── translation.json
│
├── src/
│   ├── app/                        # 앱 진입점 & 라우팅
│   │   ├── App.tsx                 #   루트 컴포넌트
│   │   ├── routes.tsx              #   라우트 정의 (React Router)
│   │   ├── providers.tsx           #   글로벌 Provider 조합
│   │   └── main.tsx                #   엔트리포인트
│   │
│   ├── components/                 # 공통 컴포넌트
│   │   ├── ui/                     #   shadcn/ui 컴포넌트 (CLI로 설치)
│   │   │   ├── button.tsx
│   │   │   ├── dialog.tsx
│   │   │   ├── data-table.tsx
│   │   │   ├── command.tsx
│   │   │   ├── sonner.tsx          #   토스트 알림
│   │   │   └── ...
│   │   ├── layout/                 #   레이아웃 컴포넌트
│   │   │   ├── AppLayout.tsx       #     전체 레이아웃 (Sidebar + Header + Content)
│   │   │   ├── Sidebar.tsx         #     좌측 내비게이션
│   │   │   ├── Header.tsx          #     상단 헤더
│   │   │   ├── BreadcrumbNav.tsx   #     브레드크럼
│   │   │   └── BottomPanel.tsx     #     하단 터미널/로그 패널
│   │   ├── shared/                 #   공유 비즈니스 컴포넌트
│   │   │   ├── ResourceTable.tsx   #     K8s 리소스 테이블 (공통)
│   │   │   ├── YamlEditor.tsx      #     Monaco YAML 에디터
│   │   │   ├── PodTerminal.tsx     #     Pod exec 터미널 (xterm.js)
│   │   │   ├── LogViewer.tsx       #     로그 스트리밍 뷰어
│   │   │   ├── StatusBadge.tsx     #     K8s 리소스 상태 뱃지
│   │   │   ├── ResourceYamlDiff.tsx #    YAML diff 뷰어
│   │   │   ├── ConfirmDialog.tsx   #     확인 다이얼로그
│   │   │   ├── EmptyState.tsx      #     빈 상태 UI
│   │   │   ├── ErrorBoundary.tsx   #     에러 바운더리
│   │   │   └── LoadingSkeleton.tsx  #    스켈레톤 로딩
│   │   └── charts/                 #   차트 컴포넌트
│   │       ├── CpuUsageChart.tsx
│   │       ├── MemoryUsageChart.tsx
│   │       ├── PodStatusDonut.tsx
│   │       └── MetricLineChart.tsx
│   │
│   ├── features/                   # 기능별 모듈 (핵심 구조)
│   │   ├── auth/                   #   인증
│   │   │   ├── components/
│   │   │   │   ├── LoginForm.tsx
│   │   │   │   └── OAuthCallback.tsx
│   │   │   ├── hooks/
│   │   │   │   └── useAuth.ts
│   │   │   ├── api/
│   │   │   │   └── authApi.ts
│   │   │   ├── stores/
│   │   │   │   └── authStore.ts
│   │   │   ├── types/
│   │   │   │   └── auth.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── cluster/                #   클러스터 관리
│   │   │   ├── components/
│   │   │   │   ├── ClusterList.tsx
│   │   │   │   ├── ClusterCard.tsx
│   │   │   │   ├── ClusterDetail.tsx
│   │   │   │   ├── ClusterRegisterForm.tsx
│   │   │   │   ├── ClusterHealthIndicator.tsx
│   │   │   │   └── NodeList.tsx
│   │   │   ├── hooks/
│   │   │   │   ├── useClusterList.ts
│   │   │   │   ├── useClusterDetail.ts
│   │   │   │   └── useClusterHealth.ts
│   │   │   ├── api/
│   │   │   │   └── clusterApi.ts
│   │   │   ├── types/
│   │   │   │   └── cluster.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── workload/               #   워크로드 관리
│   │   │   ├── components/
│   │   │   │   ├── DeploymentList.tsx
│   │   │   │   ├── DeploymentDetail.tsx
│   │   │   │   ├── PodList.tsx
│   │   │   │   ├── PodDetail.tsx
│   │   │   │   ├── StatefulSetList.tsx
│   │   │   │   ├── DaemonSetList.tsx
│   │   │   │   ├── JobList.tsx
│   │   │   │   └── CronJobList.tsx
│   │   │   ├── hooks/
│   │   │   │   ├── usePodList.ts
│   │   │   │   ├── useDeploymentList.ts
│   │   │   │   └── useWorkloadWatch.ts
│   │   │   ├── api/
│   │   │   │   └── workloadApi.ts
│   │   │   ├── types/
│   │   │   │   └── workload.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── network/                #   서비스/네트워킹
│   │   ├── storage/                #   스토리지
│   │   ├── config/                 #   ConfigMap/Secret
│   │   ├── workspace/              #   워크스페이스
│   │   ├── monitor/                #   모니터링
│   │   ├── logging/                #   로깅
│   │   ├── devops/                 #   CI/CD
│   │   ├── appstore/               #   앱 스토어
│   │   ├── edge/                   #   엣지 관리
│   │   ├── notification/           #   알림
│   │   ├── access-control/         #   접근 제어 (RBAC)
│   │   ├── dashboard/              #   대시보드
│   │   └── settings/               #   플랫폼 설정
│   │
│   ├── hooks/                      # 글로벌 커스텀 훅
│   │   ├── useK8sWatch.ts          #   K8s Watch SSE 훅
│   │   ├── useK8sExec.ts           #   Pod exec WebSocket 훅
│   │   ├── useClusterContext.ts    #   현재 클러스터/네임스페이스 컨텍스트
│   │   ├── useRbacCheck.ts         #   권한 체크 훅
│   │   ├── useDebounce.ts          #   디바운스
│   │   ├── useMediaQuery.ts        #   반응형
│   │   └── useLocalStorage.ts      #   로컬 스토리지
│   │
│   ├── stores/                     # 글로벌 Zustand 스토어
│   │   ├── clusterStore.ts         #   클러스터/네임스페이스 컨텍스트
│   │   ├── uiStore.ts              #   UI 상태 (사이드바, 테마, 레이아웃)
│   │   └── terminalStore.ts        #   터미널 세션 관리
│   │
│   ├── lib/                        # 유틸리티 & 설정
│   │   ├── api/                    #   API 클라이언트
│   │   │   ├── client.ts           #     Axios/ky 인스턴스
│   │   │   ├── interceptors.ts     #     요청/응답 인터셉터
│   │   │   ├── types.ts            #     API 공통 타입 (ApiResponse, PageResponse...)
│   │   │   └── sse.ts              #     SSE 클라이언트 유틸
│   │   ├── query/                  #   TanStack Query 설정
│   │   │   ├── queryClient.ts      #     QueryClient 생성/설정
│   │   │   └── queryKeys.ts        #     쿼리 키 팩토리
│   │   ├── utils/                  #   유틸리티 함수
│   │   │   ├── format.ts           #     포매팅 (bytes, CPU, date, age)
│   │   │   ├── k8s.ts              #     K8s 리소스 유틸
│   │   │   ├── validation.ts       #     Zod 스키마 공통
│   │   │   └── cn.ts               #     clsx + tailwind-merge 헬퍼
│   │   └── i18n/                   #   국제화 설정
│   │       └── i18n.ts
│   │
│   ├── styles/                     # 글로벌 스타일
│   │   ├── globals.css             #   Tailwind 디렉티브, CSS 변수
│   │   └── themes/                 #   테마 정의
│   │       ├── light.css
│   │       └── dark.css
│   │
│   └── types/                      # 글로벌 타입
│       ├── global.d.ts             #   전역 타입 선언
│       └── vite-env.d.ts           #   Vite 환경 타입
│
├── .env                            # 기본 환경변수 (git 추적)
├── .env.local                      # 로컬 오버라이드 (git 무시)
├── .env.development
├── .env.staging
├── .env.production
├── .eslintrc.cjs                   # ESLint 설정
├── .prettierrc                     # Prettier 설정
├── components.json                 # shadcn/ui 설정
├── index.html                      # Vite 엔트리 HTML
├── package.json
├── postcss.config.js
├── tailwind.config.ts              # Tailwind 설정
├── tsconfig.json                   # TypeScript 설정
├── tsconfig.node.json
└── vite.config.ts                  # Vite 설정
```

### 1.2 Feature 모듈 내부 규칙

```
features/{feature-name}/
├── components/        # 기능 전용 컴포넌트 (PascalCase.tsx)
├── hooks/             # 기능 전용 훅 (camelCase.ts)
├── api/               # API 호출 함수 (camelCase.ts)
├── stores/            # 기능 전용 Zustand 스토어 (선택, camelCase.ts)
├── types/             # 타입 정의 (camelCase.ts)
├── utils/             # 기능 전용 유틸 (선택, camelCase.ts)
└── index.ts           # 공개 API (barrel export)
```

#### Barrel Export 규칙

```typescript
// features/cluster/index.ts
// [REQUIRED] 외부에 노출할 것만 export
export { ClusterList } from './components/ClusterList';
export { ClusterDetail } from './components/ClusterDetail';
export { useClusterList } from './hooks/useClusterList';
export { useClusterDetail } from './hooks/useClusterDetail';
export type { ClusterInfo, ClusterState } from './types/cluster';

// [RULE] 다른 feature에서 참조 시 반드시 barrel export를 통해 접근
// Good: import { ClusterList } from '@/features/cluster';
// Bad:  import { ClusterList } from '@/features/cluster/components/ClusterList';
```

#### Feature 간 의존성 규칙

```
[RULE] Feature 모듈 간 순환 의존 금지
[RULE] Feature → components/shared 참조 허용
[RULE] Feature → lib/, hooks/, stores/ 참조 허용
[RULE] Feature → 다른 Feature의 barrel export만 참조 허용
[RULE] components/shared → Feature 참조 금지 (공통 컴포넌트는 feature에 의존하지 않음)
```

---

## 2. 빌드 & 도구 설정

### 2.1 Vite 설정

```typescript
// vite.config.ts
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tsconfigPaths from 'vite-tsconfig-paths';

export default defineConfig({
  plugins: [
    react(),
    tsconfigPaths(),
  ],
  resolve: {
    alias: {
      '@': '/src',
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true,
      },
    },
  },
  build: {
    target: 'esnext',
    sourcemap: true,
    rollupOptions: {
      output: {
        manualChunks: {
          vendor: ['react', 'react-dom', 'react-router-dom'],
          query: ['@tanstack/react-query'],
          editor: ['@monaco-editor/react'],
          terminal: ['@xterm/xterm'],
          charts: ['recharts'],
          ui: ['@radix-ui/react-dialog', '@radix-ui/react-dropdown-menu',
               '@radix-ui/react-select', '@radix-ui/react-tabs'],
        },
      },
    },
  },
});
```

### 2.2 TypeScript 설정

```json
// tsconfig.json
{
  "compilerOptions": {
    "target": "ESNext",
    "lib": ["DOM", "DOM.Iterable", "ESNext"],
    "module": "ESNext",
    "moduleResolution": "bundler",
    "jsx": "react-jsx",
    "strict": true,
    "noUncheckedIndexedAccess": true,
    "noImplicitOverride": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "exactOptionalPropertyTypes": false,
    "forceConsistentCasingInFileNames": true,
    "skipLibCheck": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    },
    "types": ["vite/client"]
  },
  "include": ["src"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

### 2.3 ESLint 설정

```javascript
// .eslintrc.cjs
module.exports = {
  root: true,
  env: { browser: true, es2024: true },
  extends: [
    'eslint:recommended',
    'plugin:@typescript-eslint/strict-type-checked',
    'plugin:@typescript-eslint/stylistic-type-checked',
    'plugin:react/recommended',
    'plugin:react/jsx-runtime',
    'plugin:react-hooks/recommended',
    'plugin:@tanstack/eslint-plugin-query/recommended',
    'prettier',
  ],
  parser: '@typescript-eslint/parser',
  parserOptions: {
    ecmaVersion: 'latest',
    sourceType: 'module',
    project: ['./tsconfig.json'],
  },
  plugins: ['@typescript-eslint', 'react-refresh'],
  rules: {
    // React
    'react-refresh/only-export-components': ['warn', { allowConstantExport: true }],
    'react/prop-types': 'off',

    // TypeScript
    '@typescript-eslint/no-unused-vars': ['error', { argsIgnorePattern: '^_' }],
    '@typescript-eslint/consistent-type-imports': ['error', { prefer: 'type-imports' }],
    '@typescript-eslint/no-explicit-any': 'error',
    '@typescript-eslint/no-non-null-assertion': 'warn',

    // Import 순서
    'import/order': ['error', {
      groups: ['builtin', 'external', 'internal', 'parent', 'sibling', 'index'],
      pathGroups: [
        { pattern: 'react', group: 'external', position: 'before' },
        { pattern: '@/**', group: 'internal' },
      ],
      'newlines-between': 'always',
      alphabetize: { order: 'asc' },
    }],

    // 네이밍 컨벤션
    '@typescript-eslint/naming-convention': [
      'error',
      { selector: 'typeLike', format: ['PascalCase'] },
      { selector: 'variable', format: ['camelCase', 'UPPER_CASE', 'PascalCase'] },
      { selector: 'function', format: ['camelCase', 'PascalCase'] },
    ],
  },
  settings: {
    react: { version: 'detect' },
  },
};
```

### 2.4 Prettier 설정

```json
// .prettierrc
{
  "semi": true,
  "singleQuote": true,
  "tabWidth": 2,
  "trailingComma": "all",
  "printWidth": 100,
  "bracketSpacing": true,
  "arrowParens": "always",
  "endOfLine": "lf",
  "plugins": ["prettier-plugin-tailwindcss"]
}
```

### 2.5 shadcn/ui 설정

```json
// components.json
{
  "$schema": "https://ui.shadcn.com/schema.json",
  "style": "new-york",
  "rsc": false,
  "tsx": true,
  "tailwind": {
    "config": "tailwind.config.ts",
    "css": "src/styles/globals.css",
    "baseColor": "zinc",
    "cssVariables": true
  },
  "aliases": {
    "components": "@/components",
    "utils": "@/lib/utils/cn",
    "ui": "@/components/ui",
    "lib": "@/lib",
    "hooks": "@/hooks"
  }
}
```

---

## 3. 컴포넌트 아키텍처 패턴

### 3.1 컴포넌트 분류 체계

```
Layer 1: UI 프리미티브        → components/ui/       (shadcn/ui, 순수 UI)
Layer 2: 공유 비즈니스 컴포넌트 → components/shared/   (K8s 도메인 공통)
Layer 3: 기능 컴포넌트         → features/*/components/ (기능 전용)
Layer 4: 페이지 컴포넌트       → features/*/components/ (라우트 매핑, 조합)
Layer 5: 레이아웃 컴포넌트     → components/layout/   (전체 레이아웃 틀)
```

### 3.2 컴포넌트 작성 표준

```typescript
// ── 컴포넌트 기본 패턴 ──

// [RULE] 함수 선언식 사용 (export function, arrow function 금지)
// [RULE] Props 타입은 {ComponentName}Props 패턴
// [RULE] named export만 사용 (default export 금지)

type ClusterCardProps = {
  cluster: ClusterInfo;
  onSelect: (clusterId: string) => void;
  isActive?: boolean;
};

export function ClusterCard({ cluster, onSelect, isActive = false }: ClusterCardProps) {
  return (
    <Card
      className={cn('cursor-pointer transition-colors', isActive && 'border-primary')}
      onClick={() => onSelect(cluster.id)}
    >
      <CardHeader>
        <CardTitle>{cluster.name}</CardTitle>
        <StatusBadge status={cluster.state} />
      </CardHeader>
      <CardContent>
        <p className="text-sm text-muted-foreground">
          {cluster.nodeCount} nodes | {cluster.version}
        </p>
      </CardContent>
    </Card>
  );
}
```

### 3.3 컴포넌트 합성 패턴

```typescript
// ── Compound Component 패턴 (복잡한 UI에 사용) ──

type ResourceDetailProps = {
  children: React.ReactNode;
  resource: KubernetesResource;
};

export function ResourceDetail({ children, resource }: ResourceDetailProps) {
  return (
    <ResourceDetailContext.Provider value={{ resource }}>
      <div className="space-y-6">{children}</div>
    </ResourceDetailContext.Provider>
  );
}

// 서브 컴포넌트
ResourceDetail.Header = function ResourceDetailHeader() {
  const { resource } = useResourceDetailContext();
  return (
    <div className="flex items-center justify-between">
      <h2 className="text-2xl font-bold">{resource.metadata.name}</h2>
      <StatusBadge status={resource.status} />
    </div>
  );
};

ResourceDetail.Metadata = function ResourceDetailMetadata() { /* ... */ };
ResourceDetail.Yaml = function ResourceDetailYaml() { /* ... */ };
ResourceDetail.Events = function ResourceDetailEvents() { /* ... */ };

// 사용 예시
<ResourceDetail resource={deployment}>
  <ResourceDetail.Header />
  <Tabs defaultValue="overview">
    <TabsList>
      <TabsTrigger value="overview">Overview</TabsTrigger>
      <TabsTrigger value="yaml">YAML</TabsTrigger>
      <TabsTrigger value="events">Events</TabsTrigger>
    </TabsList>
    <TabsContent value="overview"><ResourceDetail.Metadata /></TabsContent>
    <TabsContent value="yaml"><ResourceDetail.Yaml /></TabsContent>
    <TabsContent value="events"><ResourceDetail.Events /></TabsContent>
  </Tabs>
</ResourceDetail>
```

### 3.4 페이지 컴포넌트 패턴

```typescript
// ── 페이지 컴포넌트: 데이터 로딩 + 조합 역할 ──

// features/cluster/components/ClusterListPage.tsx
export function ClusterListPage() {
  const { data, isLoading, error } = useClusterList();
  const [search, setSearch] = useQueryState('search');

  if (isLoading) return <LoadingSkeleton type="table" />;
  if (error) return <ErrorState error={error} />;
  if (!data?.items.length) return <EmptyState title="등록된 클러스터가 없습니다." />;

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">클러스터 관리</h1>
        <Button asChild>
          <Link to="/clusters/register">클러스터 등록</Link>
        </Button>
      </div>
      <Input
        placeholder="클러스터 검색..."
        value={search ?? ''}
        onChange={(e) => setSearch(e.target.value || null)}
      />
      <ClusterList clusters={data.items} />
    </div>
  );
}
```

---

## 4. 상태 관리 전략

### 4.1 상태 분류 원칙

```
┌─────────────────────────────────────────────────────────────────────┐
│                        상태 관리 매트릭스                            │
├──────────────────┬──────────────────┬──────────────────────────────┤
│ 상태 유형         │ 관리 도구         │ 예시                         │
├──────────────────┼──────────────────┼──────────────────────────────┤
│ 서버 상태         │ TanStack Query   │ K8s 리소스, 사용자 정보,      │
│ (Server State)   │                  │ 클러스터 목록, 메트릭 데이터    │
├──────────────────┼──────────────────┼──────────────────────────────┤
│ 클라이언트 상태    │ Zustand          │ 현재 클러스터/네임스페이스,     │
│ (Client State)   │                  │ 사이드바 접힘, 테마, 터미널 탭  │
├──────────────────┼──────────────────┼──────────────────────────────┤
│ URL 상태          │ nuqs             │ 테이블 필터, 정렬, 페이지,     │
│ (URL State)      │ (useQueryState)  │ 검색어, 뷰 모드               │
├──────────────────┼──────────────────┼──────────────────────────────┤
│ 폼 상태           │ React Hook Form  │ 리소스 생성/수정 폼,          │
│ (Form State)     │ + Zod            │ 클러스터 등록 폼              │
├──────────────────┼──────────────────┼──────────────────────────────┤
│ 컴포넌트 로컬 상태 │ useState         │ 드롭다운 열림, 툴팁 표시,      │
│ (Local State)    │                  │ 모달 열림/닫힘                │
└──────────────────┴──────────────────┴──────────────────────────────┘
```

**[RULE] 선택 우선순위:**
1. URL 상태로 표현 가능한가? → **nuqs** (공유 가능한 링크)
2. 서버에서 가져온 데이터인가? → **TanStack Query** (캐시, 재검증)
3. 여러 컴포넌트가 공유하는 클라이언트 상태인가? → **Zustand**
4. 폼 입력 상태인가? → **React Hook Form**
5. 컴포넌트 내부에서만 사용하는가? → **useState**

### 4.2 TanStack Query 패턴

#### QueryClient 설정

```typescript
// lib/query/queryClient.ts
import { QueryClient } from '@tanstack/react-query';

export function createQueryClient(): QueryClient {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 30 * 1000,            // 30초 (K8s 리소스는 자주 변경)
        gcTime: 5 * 60 * 1000,           // 5분
        refetchOnWindowFocus: true,       // 탭 전환 시 재요청
        refetchOnReconnect: true,
        retry: (failureCount, error) => {
          if (error instanceof ApiError) {
            if (error.status === 401) return false;   // 인증 실패: 재시도 안함
            if (error.status === 403) return false;   // 권한 없음: 재시도 안함
            if (error.status === 404) return false;   // 미발견: 재시도 안함
            if (error.status >= 500) return failureCount < 3;
          }
          return failureCount < 3;
        },
      },
      mutations: {
        retry: false,
      },
    },
  });
}
```

#### Query Key 팩토리

```typescript
// lib/query/queryKeys.ts

// [PATTERN] 계층적 쿼리 키로 세밀한 무효화 제어
export const queryKeys = {
  clusters: {
    all: ['clusters'] as const,
    lists: () => [...queryKeys.clusters.all, 'list'] as const,
    list: (filters: ClusterFilters) =>
      [...queryKeys.clusters.lists(), filters] as const,
    details: () => [...queryKeys.clusters.all, 'detail'] as const,
    detail: (clusterId: string) =>
      [...queryKeys.clusters.details(), clusterId] as const,
    health: (clusterId: string) =>
      [...queryKeys.clusters.detail(clusterId), 'health'] as const,
    nodes: (clusterId: string) =>
      [...queryKeys.clusters.detail(clusterId), 'nodes'] as const,
  },

  // K8s 리소스: 클러스터 + 네임스페이스 스코프
  resources: {
    all: (clusterId: string) => ['resources', clusterId] as const,
    byKind: (clusterId: string, kind: string) =>
      [...queryKeys.resources.all(clusterId), kind] as const,
    list: (clusterId: string, kind: string, namespace: string, filters?: ResourceFilters) =>
      [...queryKeys.resources.byKind(clusterId, kind), namespace, filters] as const,
    detail: (clusterId: string, kind: string, namespace: string, name: string) =>
      [...queryKeys.resources.byKind(clusterId, kind), namespace, name] as const,
  },

  workspaces: {
    all: ['workspaces'] as const,
    list: (filters?: WorkspaceFilters) =>
      [...queryKeys.workspaces.all, 'list', filters] as const,
    detail: (workspaceId: string) =>
      [...queryKeys.workspaces.all, workspaceId] as const,
    members: (workspaceId: string) =>
      [...queryKeys.workspaces.detail(workspaceId), 'members'] as const,
  },

  monitoring: {
    metrics: (clusterId: string, query: string, range: TimeRange) =>
      ['monitoring', clusterId, 'metrics', query, range] as const,
    dashboards: (clusterId: string) =>
      ['monitoring', clusterId, 'dashboards'] as const,
  },

  user: {
    current: ['user', 'current'] as const,
    permissions: (scope: string) => ['user', 'permissions', scope] as const,
  },
} as const;
```

#### 데이터 페칭 훅 패턴

```typescript
// features/cluster/hooks/useClusterList.ts
import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { clusterApi } from '../api/clusterApi';
import type { ClusterFilters } from '../types/cluster';

export function useClusterList(filters?: ClusterFilters) {
  return useQuery({
    queryKey: queryKeys.clusters.list(filters ?? {}),
    queryFn: () => clusterApi.list(filters),
  });
}

// features/cluster/hooks/useClusterDetail.ts
export function useClusterDetail(clusterId: string) {
  return useQuery({
    queryKey: queryKeys.clusters.detail(clusterId),
    queryFn: () => clusterApi.getById(clusterId),
    enabled: !!clusterId,   // clusterId 없으면 요청 안함
  });
}
```

#### Mutation 패턴 (낙관적 업데이트 포함)

```typescript
// features/cluster/hooks/useRegisterCluster.ts
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { clusterApi } from '../api/clusterApi';
import { toast } from 'sonner';

export function useRegisterCluster() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: clusterApi.register,
    onSuccess: (newCluster) => {
      // 클러스터 목록 캐시 무효화
      queryClient.invalidateQueries({ queryKey: queryKeys.clusters.lists() });
      toast.success(`클러스터 "${newCluster.name}"이(가) 등록되었습니다.`);
    },
    onError: (error) => {
      if (error instanceof ApiError) {
        toast.error(error.message);
      }
    },
  });
}

// 낙관적 업데이트 예시 (리소스 삭제)
export function useDeleteResource(clusterId: string, kind: string, namespace: string) {
  const queryClient = useQueryClient();
  const listKey = queryKeys.resources.list(clusterId, kind, namespace);

  return useMutation({
    mutationFn: ({ name }: { name: string }) =>
      resourceApi.delete(clusterId, kind, namespace, name),
    onMutate: async ({ name }) => {
      // 진행 중인 쿼리 취소
      await queryClient.cancelQueries({ queryKey: listKey });
      // 현재 캐시 스냅샷
      const previous = queryClient.getQueryData(listKey);
      // 낙관적으로 목록에서 제거
      queryClient.setQueryData(listKey, (old: ResourceListResponse | undefined) => {
        if (!old) return old;
        return {
          ...old,
          items: old.items.filter((item) => item.metadata.name !== name),
        };
      });
      return { previous };
    },
    onError: (_err, _vars, context) => {
      // 실패 시 롤백
      if (context?.previous) {
        queryClient.setQueryData(listKey, context.previous);
      }
      toast.error('리소스 삭제에 실패했습니다.');
    },
    onSettled: () => {
      // 성공/실패 모두 캐시 재검증
      queryClient.invalidateQueries({ queryKey: listKey });
    },
  });
}
```

### 4.3 Zustand 스토어 패턴

```typescript
// stores/clusterStore.ts
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

type ClusterStore = {
  // 상태
  currentClusterId: string | null;
  currentNamespace: string;
  recentClusters: string[];  // 최근 접근한 클러스터 ID 목록

  // 액션
  setCluster: (clusterId: string) => void;
  setNamespace: (namespace: string) => void;
  clearCluster: () => void;
};

export const useClusterStore = create<ClusterStore>()(
  persist(
    (set, get) => ({
      currentClusterId: null,
      currentNamespace: 'default',
      recentClusters: [],

      setCluster: (clusterId) => {
        const recent = get().recentClusters.filter((id) => id !== clusterId);
        set({
          currentClusterId: clusterId,
          currentNamespace: 'default',  // 클러스터 전환 시 네임스페이스 초기화
          recentClusters: [clusterId, ...recent].slice(0, 5),
        });
      },

      setNamespace: (namespace) => set({ currentNamespace: namespace }),

      clearCluster: () => set({
        currentClusterId: null,
        currentNamespace: 'default',
      }),
    }),
    {
      name: 'km-cluster-context',  // localStorage 키
      partialize: (state) => ({
        currentClusterId: state.currentClusterId,
        currentNamespace: state.currentNamespace,
        recentClusters: state.recentClusters,
      }),
    },
  ),
);

// stores/uiStore.ts
type UiStore = {
  sidebarCollapsed: boolean;
  theme: 'light' | 'dark' | 'system';
  bottomPanelHeight: number;
  bottomPanelVisible: boolean;

  toggleSidebar: () => void;
  setTheme: (theme: 'light' | 'dark' | 'system') => void;
  setBottomPanelHeight: (height: number) => void;
  toggleBottomPanel: () => void;
};

export const useUiStore = create<UiStore>()(
  persist(
    (set) => ({
      sidebarCollapsed: false,
      theme: 'system',
      bottomPanelHeight: 300,
      bottomPanelVisible: false,

      toggleSidebar: () => set((s) => ({ sidebarCollapsed: !s.sidebarCollapsed })),
      setTheme: (theme) => set({ theme }),
      setBottomPanelHeight: (height) => set({ bottomPanelHeight: height }),
      toggleBottomPanel: () => set((s) => ({ bottomPanelVisible: !s.bottomPanelVisible })),
    }),
    { name: 'km-ui-settings' },
  ),
);
```

### 4.4 URL 상태 패턴 (nuqs)

```typescript
// features/workload/hooks/useDeploymentFilters.ts
import { useQueryState, parseAsInteger, parseAsString } from 'nuqs';

export function useDeploymentFilters() {
  const [page, setPage] = useQueryState('page', parseAsInteger.withDefault(1));
  const [size, setSize] = useQueryState('size', parseAsInteger.withDefault(20));
  const [sort, setSort] = useQueryState('sort', parseAsString.withDefault('name,asc'));
  const [search, setSearch] = useQueryState('search');
  const [status, setStatus] = useQueryState('status');

  return {
    filters: { page, size, sort, search, status },
    setPage,
    setSize,
    setSort,
    setSearch,
    setStatus,
    // 전체 초기화
    resetFilters: () => {
      setPage(1);
      setSize(20);
      setSort('name,asc');
      setSearch(null);
      setStatus(null);
    },
  };
}

// 사용: URL이 ?page=2&size=20&sort=name,asc&search=nginx 형태로 동기화됨
// 브라우저 뒤로가기/앞으로가기 시 상태 자동 복원
```

### 4.5 폼 상태 패턴 (React Hook Form + Zod)

```typescript
// features/cluster/components/ClusterRegisterForm.tsx
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const registerClusterSchema = z.object({
  name: z
    .string()
    .min(1, '클러스터 이름은 필수입니다.')
    .max(100)
    .regex(/^[a-z0-9][a-z0-9-]*[a-z0-9]$/, 'K8s 네이밍 규칙을 따라야 합니다.'),
  displayName: z.string().max(200).optional(),
  connectionType: z.enum(['DIRECT', 'TUNNEL']),
  kubeConfig: z
    .string()
    .min(1, 'Kubeconfig는 필수입니다.')
    .refine(
      (val) => {
        try { return val.includes('apiVersion') && val.includes('clusters'); }
        catch { return false; }
      },
      { message: '올바른 kubeconfig 형식이 아닙니다.' },
    ),
});

type RegisterClusterFormData = z.infer<typeof registerClusterSchema>;

export function ClusterRegisterForm() {
  const registerCluster = useRegisterCluster();
  const navigate = useNavigate();

  const form = useForm<RegisterClusterFormData>({
    resolver: zodResolver(registerClusterSchema),
    defaultValues: {
      name: '',
      displayName: '',
      connectionType: 'DIRECT',
      kubeConfig: '',
    },
  });

  function onSubmit(data: RegisterClusterFormData) {
    registerCluster.mutate(data, {
      onSuccess: () => navigate('/clusters'),
    });
  }

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6">
        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel>클러스터 이름</FormLabel>
              <FormControl>
                <Input placeholder="my-cluster" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        {/* ... 나머지 필드 */}
        <Button type="submit" disabled={registerCluster.isPending}>
          {registerCluster.isPending ? '등록 중...' : '클러스터 등록'}
        </Button>
      </form>
    </Form>
  );
}
```

---

## 5. API 클라이언트 표준

### 5.1 HTTP 클라이언트 설정 (ky 기반)

```typescript
// lib/api/client.ts
import ky from 'ky';
import type { ApiResponse, ErrorResponse } from './types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

// 커스텀 에러 클래스
export class ApiError extends Error {
  readonly status: number;
  readonly code: string;
  readonly detail: string | null;
  readonly traceId: string;
  readonly validationErrors: ValidationError[] | null;

  constructor(errorResponse: ErrorResponse, status: number) {
    super(errorResponse.message);
    this.name = 'ApiError';
    this.status = status;
    this.code = errorResponse.code;
    this.detail = errorResponse.detail;
    this.traceId = errorResponse.traceId;
    this.validationErrors = errorResponse.validationErrors;
  }
}

export const apiClient = ky.create({
  prefixUrl: `${API_BASE_URL}/api/v1`,
  timeout: 30_000,
  retry: 0,   // TanStack Query에서 재시도 관리
  hooks: {
    beforeRequest: [
      (request) => {
        const token = localStorage.getItem('km-access-token');
        if (token) {
          request.headers.set('Authorization', `Bearer ${token}`);
        }
      },
    ],
    afterResponse: [
      async (_request, _options, response) => {
        if (response.status === 401) {
          // 토큰 갱신 시도
          const refreshed = await tryRefreshToken();
          if (!refreshed) {
            // 로그인 페이지로 리다이렉트
            window.location.href = '/login';
          }
        }
      },
    ],
    beforeError: [
      async (error) => {
        const { response } = error;
        if (response) {
          try {
            const body = await response.json() as { error: ErrorResponse };
            throw new ApiError(body.error, response.status);
          } catch (e) {
            if (e instanceof ApiError) throw e;
          }
        }
        return error;
      },
    ],
  },
});
```

### 5.2 API 공통 타입

```typescript
// lib/api/types.ts

// 백엔드 ApiResponse<T> 미러링
export type ApiResponse<T> = {
  data: T;
  meta: {
    requestId: string;
    timestamp: string;
  };
};

// 페이징 응답
export type PageResponse<T> = {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
};

// 페이징 요청 파라미터
export type PageParams = {
  page?: number;
  size?: number;
  sort?: string;
  search?: string;
};

// 에러 응답
export type ErrorResponse = {
  code: string;
  message: string;
  detail: string | null;
  timestamp: string;
  traceId: string;
  path: string;
  validationErrors: ValidationError[] | null;
};

export type ValidationError = {
  field: string;
  message: string;
  rejectedValue: unknown;
};
```

### 5.3 Feature별 API 함수 패턴

```typescript
// features/cluster/api/clusterApi.ts
import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type { ClusterInfo, RegisterClusterRequest } from '../types/cluster';

export const clusterApi = {
  list: async (params?: PageParams): Promise<PageResponse<ClusterInfo>> => {
    const response = await apiClient
      .get('clusters', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<ClusterInfo>>>();
    return response.data;
  },

  getById: async (clusterId: string): Promise<ClusterInfo> => {
    const response = await apiClient
      .get(`clusters/${clusterId}`)
      .json<ApiResponse<ClusterInfo>>();
    return response.data;
  },

  register: async (request: RegisterClusterRequest): Promise<ClusterInfo> => {
    const response = await apiClient
      .post('clusters', { json: request })
      .json<ApiResponse<ClusterInfo>>();
    return response.data;
  },

  delete: async (clusterId: string): Promise<void> => {
    await apiClient.delete(`clusters/${clusterId}`);
  },

  healthCheck: async (clusterId: string): Promise<ClusterHealth> => {
    const response = await apiClient
      .post(`clusters/${clusterId}/health-check`)
      .json<ApiResponse<ClusterHealth>>();
    return response.data;
  },
};

// features/workload/api/workloadApi.ts
export const workloadApi = {
  listDeployments: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sDeployment>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/deployments`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<PageResponse<K8sDeployment>>>();
    return response.data;
  },

  // K8s 리소스 YAML 적용
  applyYaml: async (
    clusterId: string,
    namespace: string,
    yaml: string,
    dryRun?: boolean,
  ): Promise<K8sResource> => {
    const response = await apiClient
      .post(`clusters/${clusterId}/k8s/namespaces/${namespace}/apply`, {
        json: { yaml, dryRun },
      })
      .json<ApiResponse<K8sResource>>();
    return response.data;
  },
};
```

---

## 6. 실시간 통신 패턴

### 6.1 SSE (Server-Sent Events) 훅

```typescript
// hooks/useK8sWatch.ts
import { useEffect, useRef, useCallback } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';

type WatchEvent<T> = {
  type: 'ADDED' | 'MODIFIED' | 'DELETED';
  object: T;
};

type UseK8sWatchOptions<T> = {
  kind: string;                        // 'pods', 'deployments', ...
  namespace?: string;                  // 생략 시 전체 네임스페이스
  labelSelector?: string;
  enabled?: boolean;
  onEvent?: (event: WatchEvent<T>) => void;   // 커스텀 이벤트 핸들러
};

export function useK8sWatch<T>({
  kind,
  namespace,
  labelSelector,
  enabled = true,
  onEvent,
}: UseK8sWatchOptions<T>) {
  const queryClient = useQueryClient();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const eventSourceRef = useRef<EventSource | null>(null);

  const connect = useCallback(() => {
    if (!clusterId || !enabled) return;

    const params = new URLSearchParams();
    if (namespace) params.set('namespace', namespace);
    if (labelSelector) params.set('labelSelector', labelSelector);

    const url = `/api/v1/clusters/${clusterId}/watch/${kind}?${params}`;
    const es = new EventSource(url);
    eventSourceRef.current = es;

    es.addEventListener('ADDED', handleEvent);
    es.addEventListener('MODIFIED', handleEvent);
    es.addEventListener('DELETED', handleEvent);

    es.onerror = () => {
      es.close();
      // 3초 후 자동 재연결
      setTimeout(connect, 3000);
    };

    function handleEvent(event: MessageEvent) {
      const watchEvent: WatchEvent<T> = JSON.parse(event.data);

      // TanStack Query 캐시 업데이트
      const listKey = queryKeys.resources.list(
        clusterId!, kind, namespace ?? '', undefined,
      );
      queryClient.setQueryData(listKey, (old: { items: T[] } | undefined) => {
        if (!old) return old;
        return updateResourceList(old, watchEvent);
      });

      // 커스텀 핸들러 호출
      onEvent?.(watchEvent);
    }

    return () => {
      es.close();
    };
  }, [clusterId, kind, namespace, labelSelector, enabled, queryClient, onEvent]);

  useEffect(() => {
    const cleanup = connect();
    return () => {
      eventSourceRef.current?.close();
      cleanup?.();
    };
  }, [connect]);
}

// 리스트 캐시 업데이트 유틸
function updateResourceList<T extends { metadata: { name: string; uid: string } }>(
  current: { items: T[] },
  event: WatchEvent<T>,
): { items: T[] } {
  switch (event.type) {
    case 'ADDED':
      return {
        ...current,
        items: [...current.items, event.object],
      };
    case 'MODIFIED':
      return {
        ...current,
        items: current.items.map((item) =>
          item.metadata.uid === event.object.metadata.uid ? event.object : item,
        ),
      };
    case 'DELETED':
      return {
        ...current,
        items: current.items.filter(
          (item) => item.metadata.uid !== event.object.metadata.uid,
        ),
      };
  }
}
```

### 6.2 WebSocket (Pod Exec) 훅

```typescript
// hooks/useK8sExec.ts
import { useRef, useCallback, useEffect } from 'react';
import type { Terminal } from '@xterm/xterm';

type UseK8sExecOptions = {
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
  shell?: string;              // 기본: '/bin/sh'
  onConnect?: () => void;
  onDisconnect?: () => void;
  onError?: (error: Event) => void;
};

export function useK8sExec({
  clusterId,
  namespace,
  podName,
  containerName,
  shell = '/bin/sh',
  onConnect,
  onDisconnect,
  onError,
}: UseK8sExecOptions) {
  const wsRef = useRef<WebSocket | null>(null);
  const terminalRef = useRef<Terminal | null>(null);

  const connect = useCallback((terminal: Terminal) => {
    terminalRef.current = terminal;

    const wsBaseUrl = import.meta.env.VITE_WS_BASE_URL ?? '';
    const params = new URLSearchParams({
      container: containerName,
      shell,
    });
    const url = `${wsBaseUrl}/api/v1/clusters/${clusterId}/namespaces/${namespace}/pods/${podName}/exec?${params}`;

    const ws = new WebSocket(url);
    wsRef.current = ws;

    ws.onopen = () => {
      onConnect?.();
      // 터미널 크기 전송
      ws.send(JSON.stringify({
        type: 'resize',
        cols: terminal.cols,
        rows: terminal.rows,
      }));
    };

    ws.onmessage = (event) => {
      const data = JSON.parse(event.data as string);
      if (data.type === 'stdout' || data.type === 'stderr') {
        terminal.write(data.data);
      }
    };

    ws.onclose = () => onDisconnect?.();
    ws.onerror = (event) => onError?.(event);

    // 터미널 입력 → WebSocket 전송
    terminal.onData((data) => {
      if (ws.readyState === WebSocket.OPEN) {
        ws.send(JSON.stringify({ type: 'stdin', data }));
      }
    });

    // 터미널 리사이즈 → WebSocket 전송
    terminal.onResize(({ cols, rows }) => {
      if (ws.readyState === WebSocket.OPEN) {
        ws.send(JSON.stringify({ type: 'resize', cols, rows }));
      }
    });
  }, [clusterId, namespace, podName, containerName, shell, onConnect, onDisconnect, onError]);

  const disconnect = useCallback(() => {
    wsRef.current?.close();
    wsRef.current = null;
  }, []);

  useEffect(() => {
    return () => disconnect();
  }, [disconnect]);

  return { connect, disconnect };
}
```

---

## 7. 라우팅 계층

### 7.1 라우트 정의

```typescript
// app/routes.tsx
import { createBrowserRouter, Navigate } from 'react-router-dom';
import { AppLayout } from '@/components/layout/AppLayout';

export const router = createBrowserRouter([
  // 인증
  { path: '/login', lazy: () => import('@/features/auth/components/LoginPage') },
  { path: '/oauth/callback', lazy: () => import('@/features/auth/components/OAuthCallback') },

  // 메인 레이아웃 (인증 필요)
  {
    path: '/',
    element: <AppLayout />,
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },

      // 대시보드
      { path: 'dashboard', lazy: () => import('@/features/dashboard/components/DashboardPage') },

      // 클러스터 관리
      { path: 'clusters', lazy: () => import('@/features/cluster/components/ClusterListPage') },
      { path: 'clusters/register', lazy: () => import('@/features/cluster/components/ClusterRegisterPage') },
      { path: 'clusters/:clusterId', lazy: () => import('@/features/cluster/components/ClusterDetailPage') },
      { path: 'clusters/:clusterId/nodes', lazy: () => import('@/features/cluster/components/NodeListPage') },

      // 워크로드 (클러스터 컨텍스트 하위)
      { path: 'workloads/deployments', lazy: () => import('@/features/workload/components/DeploymentListPage') },
      { path: 'workloads/deployments/:namespace/:name', lazy: () => import('@/features/workload/components/DeploymentDetailPage') },
      { path: 'workloads/pods', lazy: () => import('@/features/workload/components/PodListPage') },
      { path: 'workloads/pods/:namespace/:name', lazy: () => import('@/features/workload/components/PodDetailPage') },
      { path: 'workloads/statefulsets', lazy: () => import('@/features/workload/components/StatefulSetListPage') },
      { path: 'workloads/daemonsets', lazy: () => import('@/features/workload/components/DaemonSetListPage') },
      { path: 'workloads/jobs', lazy: () => import('@/features/workload/components/JobListPage') },
      { path: 'workloads/cronjobs', lazy: () => import('@/features/workload/components/CronJobListPage') },

      // 서비스/네트워킹
      { path: 'network/services', lazy: () => import('@/features/network/components/ServiceListPage') },
      { path: 'network/ingresses', lazy: () => import('@/features/network/components/IngressListPage') },
      { path: 'network/network-policies', lazy: () => import('@/features/network/components/NetworkPolicyListPage') },

      // 스토리지
      { path: 'storage/persistent-volumes', lazy: () => import('@/features/storage/components/PVListPage') },
      { path: 'storage/persistent-volume-claims', lazy: () => import('@/features/storage/components/PVCListPage') },
      { path: 'storage/storage-classes', lazy: () => import('@/features/storage/components/StorageClassListPage') },

      // 설정
      { path: 'configuration/configmaps', lazy: () => import('@/features/config/components/ConfigMapListPage') },
      { path: 'configuration/secrets', lazy: () => import('@/features/config/components/SecretListPage') },

      // 워크스페이스
      { path: 'workspaces', lazy: () => import('@/features/workspace/components/WorkspaceListPage') },
      { path: 'workspaces/:workspaceId', lazy: () => import('@/features/workspace/components/WorkspaceDetailPage') },

      // 모니터링
      { path: 'monitoring', lazy: () => import('@/features/monitor/components/MonitoringPage') },
      { path: 'monitoring/dashboards/:dashboardId', lazy: () => import('@/features/monitor/components/DashboardViewPage') },
      { path: 'monitoring/alerts', lazy: () => import('@/features/monitor/components/AlertListPage') },

      // 로깅
      { path: 'logging', lazy: () => import('@/features/logging/components/LogSearchPage') },
      { path: 'logging/audit', lazy: () => import('@/features/logging/components/AuditLogPage') },

      // CI/CD
      { path: 'devops/pipelines', lazy: () => import('@/features/devops/components/PipelineListPage') },
      { path: 'devops/pipelines/:pipelineId', lazy: () => import('@/features/devops/components/PipelineDetailPage') },

      // 앱 스토어
      { path: 'appstore', lazy: () => import('@/features/appstore/components/AppCatalogPage') },
      { path: 'appstore/:appId', lazy: () => import('@/features/appstore/components/AppDetailPage') },

      // 엣지 관리
      { path: 'edge/nodes', lazy: () => import('@/features/edge/components/EdgeNodeListPage') },
      { path: 'edge/devices', lazy: () => import('@/features/edge/components/DeviceListPage') },

      // 접근 제어
      { path: 'access/users', lazy: () => import('@/features/access-control/components/UserListPage') },
      { path: 'access/roles', lazy: () => import('@/features/access-control/components/RoleListPage') },

      // 플랫폼 설정
      { path: 'settings', lazy: () => import('@/features/settings/components/SettingsPage') },
    ],
  },

  // 404
  { path: '*', lazy: () => import('@/components/shared/NotFoundPage') },
]);
```

### 7.2 라우트 가드 (인증/권한)

```typescript
// components/layout/AppLayout.tsx
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '@/features/auth/hooks/useAuth';

export function AppLayout() {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) return <FullScreenLoading />;

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return (
    <div className="flex h-screen">
      <Sidebar />
      <div className="flex flex-1 flex-col overflow-hidden">
        <Header />
        <main className="flex-1 overflow-auto p-6">
          <Outlet />
        </main>
        <BottomPanel />
      </div>
    </div>
  );
}
```

### 7.3 Lazy Loading 규칙

```typescript
// [RULE] 모든 페이지 컴포넌트는 lazy import 사용
// [RULE] lazy()에서 반환하는 모듈은 { Component } named export 제공

// features/cluster/components/ClusterListPage.tsx
export function Component() {
  // 페이지 컴포넌트 구현
}
Component.displayName = 'ClusterListPage';

// [RULE] 무거운 라이브러리(monaco, xterm, recharts)는 동적 import
const MonacoEditor = lazy(() =>
  import('@monaco-editor/react').then((mod) => ({ default: mod.default })),
);
```

---

## 8. 디자인 시스템 & 테마

### 8.1 CSS 변수 (Design Tokens)

```css
/* styles/globals.css */
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer base {
  :root {
    /* ── 레이아웃 ── */
    --sidebar-width: 260px;
    --sidebar-collapsed-width: 64px;
    --header-height: 56px;
    --bottom-panel-min-height: 200px;
    --bottom-panel-max-height: 50vh;

    /* ── shadcn/ui 기본 테마 변수 (light) ── */
    --background: 0 0% 100%;
    --foreground: 240 10% 3.9%;
    --card: 0 0% 100%;
    --card-foreground: 240 10% 3.9%;
    --popover: 0 0% 100%;
    --popover-foreground: 240 10% 3.9%;
    --primary: 240 5.9% 10%;
    --primary-foreground: 0 0% 98%;
    --secondary: 240 4.8% 95.9%;
    --secondary-foreground: 240 5.9% 10%;
    --muted: 240 4.8% 95.9%;
    --muted-foreground: 240 3.8% 46.1%;
    --accent: 240 4.8% 95.9%;
    --accent-foreground: 240 5.9% 10%;
    --destructive: 0 84.2% 60.2%;
    --destructive-foreground: 0 0% 98%;
    --border: 240 5.9% 90%;
    --input: 240 5.9% 90%;
    --ring: 240 5.9% 10%;
    --radius: 0.5rem;

    /* ── K8s 상태 색상 ── */
    --status-running: 142 76% 36%;
    --status-pending: 45 93% 47%;
    --status-failed: 0 84% 60%;
    --status-succeeded: 142 76% 36%;
    --status-unknown: 240 4% 46%;
    --status-terminating: 25 95% 53%;

    /* ── 차트 색상 ── */
    --chart-cpu: 221 83% 53%;
    --chart-memory: 262 83% 58%;
    --chart-network: 142 76% 36%;
    --chart-storage: 25 95% 53%;
  }

  .dark {
    --background: 240 10% 3.9%;
    --foreground: 0 0% 98%;
    --card: 240 10% 3.9%;
    --card-foreground: 0 0% 98%;
    --popover: 240 10% 3.9%;
    --popover-foreground: 0 0% 98%;
    --primary: 0 0% 98%;
    --primary-foreground: 240 5.9% 10%;
    --secondary: 240 3.7% 15.9%;
    --secondary-foreground: 0 0% 98%;
    --muted: 240 3.7% 15.9%;
    --muted-foreground: 240 5% 64.9%;
    --accent: 240 3.7% 15.9%;
    --accent-foreground: 0 0% 98%;
    --destructive: 0 62.8% 30.6%;
    --destructive-foreground: 0 0% 98%;
    --border: 240 3.7% 15.9%;
    --input: 240 3.7% 15.9%;
    --ring: 240 4.9% 83.9%;

    /* K8s 상태 색상 (다크모드) */
    --status-running: 142 70% 45%;
    --status-pending: 45 93% 55%;
    --status-failed: 0 84% 65%;
    --status-succeeded: 142 70% 45%;
    --status-unknown: 240 5% 60%;
    --status-terminating: 25 95% 60%;
  }
}
```

### 8.2 K8s 리소스 상태 뱃지 표준

```typescript
// components/shared/StatusBadge.tsx
import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils/cn';

type K8sResourceStatus =
  | 'Running' | 'Pending' | 'Succeeded' | 'Failed'
  | 'Unknown' | 'Terminating' | 'CrashLoopBackOff'
  | 'ContainerCreating' | 'ImagePullBackOff'
  | 'Completed' | 'Error'
  // 클러스터 상태
  | 'Connected' | 'Disconnected' | 'Degraded'
  // Deployment 상태
  | 'Available' | 'Progressing' | 'Unavailable';

const STATUS_VARIANTS: Record<string, string> = {
  // 정상
  Running: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Succeeded: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Completed: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Available: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Connected: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  // 대기/진행
  Pending: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
  ContainerCreating: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
  Progressing: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
  // 실패
  Failed: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Error: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  CrashLoopBackOff: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  ImagePullBackOff: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Unavailable: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Disconnected: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  // 경고
  Terminating: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
  Degraded: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
  // 알 수 없음
  Unknown: 'bg-gray-100 text-gray-800 dark:bg-gray-900/30 dark:text-gray-400',
};

type StatusBadgeProps = {
  status: string;
  className?: string;
};

export function StatusBadge({ status, className }: StatusBadgeProps) {
  const variant = STATUS_VARIANTS[status] ?? STATUS_VARIANTS['Unknown'];
  return (
    <Badge className={cn('font-medium', variant, className)}>
      {status}
    </Badge>
  );
}
```

### 8.3 반응형 레이아웃 기준

```
브레이크포인트 (Tailwind 기본):
  sm:  640px   - 모바일 (사이드바 숨김, 모달 전환)
  md:  768px   - 태블릿 (사이드바 축소 모드)
  lg:  1024px  - 데스크톱 (기본 레이아웃)
  xl:  1280px  - 와이드 (추가 정보 패널)
  2xl: 1536px  - 울트라와이드

[RULE] 데스크톱 우선 설계 (K8s 관리 도구 특성)
[RULE] md 이하에서 사이드바는 오버레이 모드
[RULE] sm 이하에서 테이블은 카드 뷰로 전환
```

---

## 9. 공통 유틸리티 & 포매팅

### 9.1 K8s 리소스 포매팅 유틸

```typescript
// lib/utils/format.ts

/**
 * 바이트를 읽기 쉬운 단위로 변환
 * 예: 1073741824 → "1.0 Gi"
 */
export function formatBytes(bytes: number, decimals = 1): string {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'Ki', 'Mi', 'Gi', 'Ti', 'Pi'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return `${(bytes / Math.pow(k, i)).toFixed(decimals)} ${sizes[i]}`;
}

/**
 * CPU millicore를 읽기 쉬운 단위로 변환
 * 예: 500 → "500m", 2000 → "2.0"
 */
export function formatCpu(milliCores: number): string {
  if (milliCores >= 1000) {
    return `${(milliCores / 1000).toFixed(1)}`;
  }
  return `${milliCores}m`;
}

/**
 * K8s 리소스 age 표시
 * 예: "5m", "2h", "3d", "14d"
 */
export function formatAge(dateStr: string): string {
  const date = new Date(dateStr);
  const now = new Date();
  const seconds = Math.floor((now.getTime() - date.getTime()) / 1000);

  if (seconds < 60) return `${seconds}s`;
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m`;
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h`;
  return `${Math.floor(seconds / 86400)}d`;
}

/**
 * K8s 리소스 수량 문자열 파싱 (예: "100Mi", "2Gi", "500m")
 */
export function parseK8sQuantity(quantity: string): number {
  const suffixMap: Record<string, number> = {
    'm': 0.001, '': 1, 'k': 1e3, 'M': 1e6, 'G': 1e9, 'T': 1e12,
    'Ki': 1024, 'Mi': 1024 ** 2, 'Gi': 1024 ** 3, 'Ti': 1024 ** 4,
  };
  const match = quantity.match(/^(\d+(?:\.\d+)?)\s*([a-zA-Z]*)$/);
  if (!match) return 0;
  const value = parseFloat(match[1]);
  const suffix = match[2];
  return value * (suffixMap[suffix] ?? 1);
}
```

### 9.2 K8s 리소스 유틸

```typescript
// lib/utils/k8s.ts

/**
 * Pod의 가장 중요한 상태를 결정
 */
export function getPodStatus(pod: K8sPod): string {
  if (pod.metadata.deletionTimestamp) return 'Terminating';

  const containerStatuses = pod.status?.containerStatuses ?? [];

  for (const cs of containerStatuses) {
    if (cs.state?.waiting?.reason) return cs.state.waiting.reason;
    if (cs.state?.terminated?.reason) return cs.state.terminated.reason;
  }

  return pod.status?.phase ?? 'Unknown';
}

/**
 * Pod의 ready 컨테이너 수 계산
 * 예: "2/3"
 */
export function getPodReadyCount(pod: K8sPod): string {
  const total = pod.spec.containers.length;
  const ready = (pod.status?.containerStatuses ?? []).filter((cs) => cs.ready).length;
  return `${ready}/${total}`;
}

/**
 * Pod의 restart 횟수 합산
 */
export function getPodRestartCount(pod: K8sPod): number {
  return (pod.status?.containerStatuses ?? []).reduce(
    (sum, cs) => sum + cs.restartCount,
    0,
  );
}

/**
 * Deployment의 Available/Ready 상태 계산
 * 예: "3/3" (available/desired)
 */
export function getDeploymentReadyCount(deployment: K8sDeployment): string {
  const desired = deployment.spec.replicas ?? 0;
  const available = deployment.status?.availableReplicas ?? 0;
  return `${available}/${desired}`;
}
```

---

## 10. 성능 최적화 표준

### 10.1 코드 분할 전략

```
[RULE] 페이지 단위 lazy loading 필수
[RULE] 무거운 라이브러리 동적 import:
  - Monaco Editor (~3MB) → 사용 시점에 로드
  - xterm.js (~500KB) → 터미널 열 때 로드
  - Recharts (~300KB) → 차트 표시 시 로드

[RULE] Vite manualChunks 설정으로 vendor 분리
```

### 10.2 리스트 가상화

```typescript
// [RULE] 100개 이상 항목의 리스트는 가상화 필수
// components/shared/ResourceTable.tsx (TanStack Table + TanStack Virtual)
import { useVirtualizer } from '@tanstack/react-virtual';

export function ResourceTable<T>({ data, columns }: ResourceTableProps<T>) {
  const table = useReactTable({
    data,
    columns,
    getCoreRowModel: getCoreRowModel(),
    // 서버사이드 정렬/필터/페이징
    manualSorting: true,
    manualFiltering: true,
    manualPagination: true,
  });

  const parentRef = useRef<HTMLDivElement>(null);
  const { rows } = table.getRowModel();

  const virtualizer = useVirtualizer({
    count: rows.length,
    getScrollElement: () => parentRef.current,
    estimateSize: () => 48,  // 행 높이 추정값
    overscan: 10,
  });

  return (
    <div ref={parentRef} className="h-[600px] overflow-auto">
      <table className="w-full">
        <thead>{/* 헤더 렌더링 */}</thead>
        <tbody>
          {virtualizer.getVirtualItems().map((virtualRow) => {
            const row = rows[virtualRow.index];
            return (
              <tr
                key={row.id}
                style={{
                  height: `${virtualRow.size}px`,
                  transform: `translateY(${virtualRow.start}px)`,
                }}
              >
                {row.getVisibleCells().map((cell) => (
                  <td key={cell.id}>{flexRender(cell.column.columnDef.cell, cell.getContext())}</td>
                ))}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
```

### 10.3 메모이제이션 규칙

```typescript
// [RULE] useMemo/useCallback 사용 기준:
// 1. 비용이 큰 계산 (대량 데이터 필터링/정렬)
// 2. 자식 컴포넌트에 전달하는 참조 안정성이 필요한 경우
// 3. TanStack Query의 select 옵션으로 데이터 변환 시

// Good: 대량 데이터 필터링
const filteredPods = useMemo(
  () => pods.filter((pod) => matchesSearch(pod, search)),
  [pods, search],
);

// Good: TanStack Query select로 서버 데이터 변환
const { data: runningPods } = useQuery({
  queryKey: queryKeys.resources.list(clusterId, 'pods', namespace),
  queryFn: () => resourceApi.listPods(clusterId, namespace),
  select: (data) => data.items.filter((pod) => getPodStatus(pod) === 'Running'),
});

// Avoid: 간단한 계산에 불필요한 useMemo
// const fullName = useMemo(() => `${first} ${last}`, [first, last]); // 불필요
```

### 10.4 이미지 & 에셋 최적화

```
[RULE] SVG 아이콘은 lucide-react 사용 (shadcn/ui 기본 아이콘)
[RULE] K8s 리소스 아이콘은 SVG sprite 또는 인라인 SVG
[RULE] 큰 이미지는 WebP 포맷 + lazy loading
[RULE] 폰트: Inter (시스템 폰트 폴백 포함)
```

---

## 11. 에러 처리 & 로딩 상태 표준

### 11.1 에러 바운더리

```typescript
// components/shared/ErrorBoundary.tsx
import { Component, type ReactNode } from 'react';
import { Button } from '@/components/ui/button';

type ErrorBoundaryProps = {
  children: ReactNode;
  fallback?: ReactNode;
};

type ErrorBoundaryState = {
  hasError: boolean;
  error: Error | null;
};

export class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  state: ErrorBoundaryState = { hasError: false, error: null };

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return { hasError: true, error };
  }

  render() {
    if (this.state.hasError) {
      return this.props.fallback ?? (
        <div className="flex flex-col items-center justify-center gap-4 p-8">
          <h2 className="text-xl font-semibold">문제가 발생했습니다</h2>
          <p className="text-muted-foreground">{this.state.error?.message}</p>
          <Button onClick={() => this.setState({ hasError: false, error: null })}>
            다시 시도
          </Button>
        </div>
      );
    }
    return this.props.children;
  }
}
```

### 11.2 로딩 상태 표준

```typescript
// [RULE] 스켈레톤 로딩 우선 사용 (스피너 대신)
// [RULE] 페이지 전체 로딩: 스켈레톤
// [RULE] 인라인 데이터 로딩: 스켈레톤 또는 스피너
// [RULE] 버튼 액션: 버튼 내부 스피너 + disabled

// components/shared/LoadingSkeleton.tsx
type LoadingSkeletonProps = {
  type: 'table' | 'card-grid' | 'detail' | 'chart';
  count?: number;
};

export function LoadingSkeleton({ type, count = 5 }: LoadingSkeletonProps) {
  switch (type) {
    case 'table':
      return (
        <div className="space-y-3">
          <Skeleton className="h-10 w-full" />  {/* 헤더 */}
          {Array.from({ length: count }).map((_, i) => (
            <Skeleton key={i} className="h-12 w-full" />
          ))}
        </div>
      );
    case 'card-grid':
      return (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: count }).map((_, i) => (
            <Skeleton key={i} className="h-32 w-full rounded-lg" />
          ))}
        </div>
      );
    // ...
  }
}
```

---

## 12. 국제화 (i18n)

### 12.1 i18n 설정

```typescript
// lib/i18n/i18n.ts
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import Backend from 'i18next-http-backend';
import LanguageDetector from 'i18next-browser-languagedetector';

i18n
  .use(Backend)
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    fallbackLng: 'ko',
    supportedLngs: ['ko', 'en'],
    ns: ['translation', 'k8s'],   // 네임스페이스 분리
    defaultNS: 'translation',
    backend: {
      loadPath: '/locales/{{lng}}/{{ns}}.json',
    },
    interpolation: {
      escapeValue: false,
    },
  });

export default i18n;
```

### 12.2 번역 키 네이밍 규칙

```json
// public/locales/ko/translation.json
{
  "common": {
    "save": "저장",
    "cancel": "취소",
    "delete": "삭제",
    "edit": "편집",
    "create": "생성",
    "search": "검색",
    "loading": "로딩 중...",
    "noData": "데이터가 없습니다.",
    "confirm": "확인"
  },
  "cluster": {
    "title": "클러스터 관리",
    "register": "클러스터 등록",
    "name": "클러스터 이름",
    "status": "상태",
    "nodeCount": "노드 수",
    "version": "버전"
  },
  "workload": {
    "deployment": {
      "title": "디플로이먼트",
      "replicas": "레플리카",
      "ready": "Ready"
    }
  },
  "error": {
    "generic": "문제가 발생했습니다.",
    "notFound": "요청한 리소스를 찾을 수 없습니다.",
    "unauthorized": "인증이 필요합니다.",
    "forbidden": "권한이 부족합니다."
  }
}
```

```
네이밍 규칙:
- 키: dot-separated camelCase
- 구조: {feature}.{section}.{key}
- K8s 고유 용어는 k8s 네임스페이스에 분리
- 재사용 가능한 라벨은 common.* 에 배치
```

---

## 13. Provider 계층 구성

```typescript
// app/providers.tsx
import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { NuqsAdapter } from 'nuqs/adapters/react-router/v7';
import { ThemeProvider } from 'next-themes';
import { Toaster } from '@/components/ui/sonner';
import { createQueryClient } from '@/lib/query/queryClient';
import { ErrorBoundary } from '@/components/shared/ErrorBoundary';

const queryClient = createQueryClient();

type ProvidersProps = {
  children: React.ReactNode;
};

export function Providers({ children }: ProvidersProps) {
  return (
    <ErrorBoundary>
      <QueryClientProvider client={queryClient}>
        <NuqsAdapter>
          <ThemeProvider attribute="class" defaultTheme="system" enableSystem>
            {children}
            <Toaster position="top-right" richColors />
          </ThemeProvider>
        </NuqsAdapter>
        {import.meta.env.DEV && <ReactQueryDevtools initialIsOpen={false} />}
      </QueryClientProvider>
    </ErrorBoundary>
  );
}
```

---

## 14. 주요 패키지 버전 매트릭스

| 패키지 | 버전 | 용도 |
|--------|------|------|
| `react` | ^19.0 | UI 라이브러리 |
| `react-dom` | ^19.0 | DOM 렌더링 |
| `react-router-dom` | ^7.x | 라우팅 |
| `typescript` | ^5.7 | 타입 시스템 |
| `vite` | ^6.x | 빌드 도구 |
| `@tanstack/react-query` | ^5.x | 서버 상태 관리 |
| `@tanstack/react-table` | ^8.x | 데이터 테이블 |
| `@tanstack/react-virtual` | ^3.x | 리스트 가상화 |
| `zustand` | ^5.x | 클라이언트 상태 |
| `nuqs` | ^2.x | URL 상태 |
| `react-hook-form` | ^7.x | 폼 상태 |
| `zod` | ^3.x | 스키마 검증 |
| `ky` | ^1.x | HTTP 클라이언트 |
| `@monaco-editor/react` | ^4.x | YAML 에디터 |
| `@xterm/xterm` | ^5.x | 터미널 에뮬레이터 |
| `recharts` | ^2.x | 차트 |
| `tailwindcss` | ^4.x | CSS 유틸리티 |
| `lucide-react` | ^0.x | 아이콘 |
| `next-themes` | ^0.x | 테마 전환 |
| `i18next` | ^24.x | 국제화 |
| `react-i18next` | ^15.x | React i18n 바인딩 |
| `sonner` | ^2.x | 토스트 알림 |
| `date-fns` | ^4.x | 날짜 유틸 |
| `vitest` | ^3.x | 단위 테스트 |
| `@testing-library/react` | ^16.x | 컴포넌트 테스트 |
| `playwright` | ^1.x | E2E 테스트 |
