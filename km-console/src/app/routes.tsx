import { createBrowserRouter, Navigate } from 'react-router-dom';
import { AppLayout } from '@/components/layout/AppLayout';

export const router = createBrowserRouter([
  { path: '/login', lazy: () => import('@/features/auth/components/LoginPage') },

  {
    path: '/',
    element: <AppLayout />,
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },

      { path: 'dashboard', lazy: () => import('@/features/dashboard/components/DashboardPage') },

      { path: 'clusters', lazy: () => import('@/features/cluster/components/ClusterListPage') },
      {
        path: 'clusters/register',
        lazy: () => import('@/features/cluster/components/ClusterRegisterPage'),
      },
      {
        path: 'clusters/:clusterId',
        lazy: () => import('@/features/cluster/components/ClusterDetailPage'),
      },
      {
        path: 'clusters/:clusterId/nodes',
        lazy: () => import('@/features/cluster/components/NodeListPage'),
      },

      {
        path: 'workloads/deployments',
        lazy: () => import('@/features/workload/components/DeploymentListPage'),
      },
      {
        path: 'workloads/deployments/:namespace/:name',
        lazy: () => import('@/features/workload/components/DeploymentDetailPage'),
      },
      { path: 'workloads/pods', lazy: () => import('@/features/workload/components/PodListPage') },
      {
        path: 'workloads/pods/:namespace/:name',
        lazy: () => import('@/features/workload/components/PodDetailPage'),
      },
      {
        path: 'workloads/statefulsets',
        lazy: () => import('@/features/workload/components/StatefulSetListPage'),
      },
      {
        path: 'workloads/daemonsets',
        lazy: () => import('@/features/workload/components/DaemonSetListPage'),
      },
      { path: 'workloads/jobs', lazy: () => import('@/features/workload/components/JobListPage') },
      {
        path: 'workloads/cronjobs',
        lazy: () => import('@/features/workload/components/CronJobListPage'),
      },

      {
        path: 'network/services',
        lazy: () => import('@/features/network/components/ServiceListPage'),
      },
      {
        path: 'network/ingresses',
        lazy: () => import('@/features/network/components/IngressListPage'),
      },
      {
        path: 'network/network-policies',
        lazy: () => import('@/features/network/components/NetworkPolicyListPage'),
      },

      {
        path: 'storage/persistent-volumes',
        lazy: () => import('@/features/storage/components/PVListPage'),
      },
      {
        path: 'storage/persistent-volume-claims',
        lazy: () => import('@/features/storage/components/PVCListPage'),
      },
      {
        path: 'storage/storage-classes',
        lazy: () => import('@/features/storage/components/StorageClassListPage'),
      },

      {
        path: 'configuration/configmaps',
        lazy: () => import('@/features/config/components/ConfigMapListPage'),
      },
      {
        path: 'configuration/secrets',
        lazy: () => import('@/features/config/components/SecretListPage'),
      },

      {
        path: 'access/users',
        lazy: () => import('@/features/access-control/components/UserListPage'),
      },
      {
        path: 'access/roles',
        lazy: () => import('@/features/access-control/components/RoleListPage'),
      },

      {
        path: 'workspaces',
        lazy: () => import('@/features/workspace/components/WorkspaceListPage'),
      },
      {
        path: 'workspaces/create',
        lazy: () => import('@/features/workspace/components/WorkspaceCreatePage'),
      },
      {
        path: 'workspaces/:workspaceId',
        lazy: () => import('@/features/workspace/components/WorkspaceDetailPage'),
      },

      {
        path: 'monitoring',
        lazy: () => import('@/features/monitoring/components/MonitoringDashboardPage'),
      },
      {
        path: 'monitoring/dashboards',
        lazy: () => import('@/features/monitoring/components/DashboardListPage'),
      },
      {
        path: 'monitoring/dashboards/create',
        lazy: () => import('@/features/monitoring/components/DashboardEditPage'),
      },
      {
        path: 'monitoring/dashboards/:dashboardId/edit',
        lazy: () => import('@/features/monitoring/components/DashboardEditPage'),
      },
      {
        path: 'monitoring/alert-rules',
        lazy: () => import('@/features/monitoring/components/AlertRuleListPage'),
      },
      {
        path: 'monitoring/alerts',
        lazy: () => import('@/features/monitoring/components/ActiveAlertsPage'),
      },

      { path: 'audit-logs', lazy: () => import('@/features/logging/components/AuditLogPage') },

      {
        path: 'notifications/channels',
        lazy: () => import('@/features/notification/components/NotificationChannelPage'),
      },
      {
        path: 'notifications/subscriptions',
        lazy: () => import('@/features/notification/components/NotificationSubscriptionPage'),
      },

      // DevOps
      {
        path: 'devops/pipelines',
        lazy: () => import('@/features/devops/components/PipelineListPage'),
      },
      {
        path: 'devops/pipelines/:pipelineId',
        lazy: () => import('@/features/devops/components/PipelineDetailPage'),
      },
      {
        path: 'devops/git-repositories',
        lazy: () => import('@/features/devops/components/GitRepositoryListPage'),
      },
      {
        path: 'devops/argocd',
        lazy: () => import('@/features/devops/components/ArgoCDAppListPage'),
      },

      // AppStore
      { path: 'appstore', lazy: () => import('@/features/appstore/components/CatalogPage') },
      {
        path: 'appstore/catalog/:appId',
        lazy: () => import('@/features/appstore/components/AppDetailPage'),
      },
      {
        path: 'appstore/releases',
        lazy: () => import('@/features/appstore/components/ReleaseListPage'),
      },
      {
        path: 'appstore/releases/:releaseName',
        lazy: () => import('@/features/appstore/components/ReleaseDetailPage'),
      },
      {
        path: 'appstore/repositories',
        lazy: () => import('@/features/appstore/components/ChartRepoListPage'),
      },

      // Edge
      { path: 'edge/nodes', lazy: () => import('@/features/edge/components/EdgeNodeListPage') },
      {
        path: 'edge/nodes/:nodeName',
        lazy: () => import('@/features/edge/components/EdgeNodeDetailPage'),
      },
      { path: 'edge/devices', lazy: () => import('@/features/edge/components/DeviceListPage') },
      {
        path: 'edge/devices/:deviceName',
        lazy: () => import('@/features/edge/components/DeviceDetailPage'),
      },
      {
        path: 'edge/device-models',
        lazy: () => import('@/features/edge/components/DeviceModelListPage'),
      },
    ],
  },

  { path: '*', lazy: () => import('@/components/shared/NotFoundPage') },
]);
