import { Link, useLocation } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';

const ROUTE_LABELS: Record<string, string> = {
  dashboard: '대시보드',
  clusters: '클러스터',
  register: '등록',
  workloads: '워크로드',
  deployments: '디플로이먼트',
  pods: '파드',
  statefulsets: '스테이트풀셋',
  daemonsets: '데몬셋',
  jobs: '잡',
  cronjobs: '크론잡',
  network: '네트워크',
  services: '서비스',
  ingresses: '인그레스',
  'network-policies': '네트워크 정책',
  storage: '스토리지',
  'persistent-volumes': '영구 볼륨',
  'persistent-volume-claims': '영구 볼륨 클레임',
  'storage-classes': '스토리지 클래스',
  configuration: '설정',
  configmaps: '컨피그맵',
  secrets: '시크릿',
  access: '접근 제어',
  users: '사용자',
  roles: '역할',
  nodes: '노드',
};

export function BreadcrumbNav() {
  const location = useLocation();
  const segments = location.pathname.split('/').filter(Boolean);

  if (segments.length === 0) return null;

  return (
    <nav className="flex items-center gap-1 text-sm text-[hsl(var(--muted-foreground))]">
      {segments.map((segment, index) => {
        const path = `/${segments.slice(0, index + 1).join('/')}`;
        const label = ROUTE_LABELS[segment] ?? segment;
        const isLast = index === segments.length - 1;

        return (
          <span key={path} className="flex items-center gap-1">
            {index > 0 && <ChevronRight className="h-3 w-3" />}
            {isLast ? (
              <span className="font-medium text-[hsl(var(--foreground))]">{label}</span>
            ) : (
              <Link to={path} className="hover:text-[hsl(var(--foreground))]">
                {label}
              </Link>
            )}
          </span>
        );
      })}
    </nav>
  );
}
