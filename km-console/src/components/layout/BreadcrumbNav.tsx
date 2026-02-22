import { useTranslation } from 'react-i18next';
import { Link, useLocation } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';

const SEGMENT_KEYS: Record<string, string> = {
  dashboard: 'nav.dashboard',
  clusters: 'nav.clusters',
  register: 'common.register',
  workloads: 'nav.workloads',
  deployments: 'nav.deployments',
  pods: 'nav.pods',
  statefulsets: 'nav.statefulsets',
  daemonsets: 'nav.daemonsets',
  jobs: 'nav.jobs',
  cronjobs: 'nav.cronjobs',
  network: 'nav.network',
  services: 'nav.services',
  ingresses: 'nav.ingresses',
  'network-policies': 'nav.networkPolicies',
  storage: 'nav.storage',
  'persistent-volumes': 'nav.persistentVolumes',
  'persistent-volume-claims': 'nav.persistentVolumeClaims',
  'storage-classes': 'nav.storageClasses',
  configuration: 'nav.configuration',
  configmaps: 'nav.configmaps',
  secrets: 'nav.secrets',
  access: 'nav.accessControl',
  users: 'nav.users',
  roles: 'nav.roles',
  nodes: 'cluster.nodes',
  monitoring: 'nav.monitoring',
  'alert-rules': 'nav.alertRules',
  'active-alerts': 'nav.activeAlerts',
  notifications: 'nav.notifications',
  channels: 'nav.notificationChannels',
  subscriptions: 'nav.notificationSubscriptions',
  workspaces: 'nav.workspaces',
  'audit-logs': 'nav.auditLogs',
  devops: 'nav.devops',
  pipelines: 'nav.pipelines',
  'git-repos': 'nav.gitRepositories',
  argocd: 'nav.argocd',
  appstore: 'nav.appstore',
  catalog: 'nav.catalog',
  'installed-apps': 'nav.installedApps',
  'chart-repos': 'nav.chartRepositories',
  edge: 'nav.edge',
  'edge-nodes': 'nav.edgeNodes',
  devices: 'nav.devices',
  'device-models': 'nav.deviceModels',
};

export function BreadcrumbNav() {
  const { t } = useTranslation();
  const location = useLocation();
  const segments = location.pathname.split('/').filter(Boolean);

  if (segments.length === 0) return null;

  return (
    <nav className="flex items-center gap-1 text-sm text-[hsl(var(--muted-foreground))]">
      {segments.map((segment, index) => {
        const path = `/${segments.slice(0, index + 1).join('/')}`;
        const label = SEGMENT_KEYS[segment] ? t(SEGMENT_KEYS[segment]) : segment;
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
