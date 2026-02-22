import { Link, useLocation } from 'react-router-dom';
import {
  LayoutDashboard,
  Server,
  Box,
  Network,
  HardDrive,
  Settings,
  Shield,
  ChevronDown,
  ChevronRight,
  PanelLeftClose,
  PanelLeft,
  Layers,
  Activity,
  FileText,
  Bell,
  GitBranch,
  Package,
  Radio,
} from 'lucide-react';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { cn } from '@/lib/utils/cn';
import { useUiStore } from '@/stores/uiStore';
import { Button } from '@/components/ui/button';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from '@/components/ui/collapsible';

type NavItem = {
  label: string;
  href: string;
  icon?: React.ReactNode;
};

type NavGroup = {
  label: string;
  icon: React.ReactNode;
  items: NavItem[];
  defaultOpen?: boolean;
};

export function Sidebar() {
  const { t } = useTranslation();
  const location = useLocation();
  const sidebarCollapsed = useUiStore((s) => s.sidebarCollapsed);
  const toggleSidebar = useUiStore((s) => s.toggleSidebar);

  const navGroups: NavGroup[] = [
    {
      label: t('nav.workloads'),
      icon: <Box className="h-4 w-4" />,
      items: [
        { label: t('nav.deployments'), href: '/workloads/deployments' },
        { label: t('nav.pods'), href: '/workloads/pods' },
        { label: t('nav.statefulsets'), href: '/workloads/statefulsets' },
        { label: t('nav.daemonsets'), href: '/workloads/daemonsets' },
        { label: t('nav.jobs'), href: '/workloads/jobs' },
        { label: t('nav.cronjobs'), href: '/workloads/cronjobs' },
      ],
    },
    {
      label: t('nav.network'),
      icon: <Network className="h-4 w-4" />,
      items: [
        { label: t('nav.services'), href: '/network/services' },
        { label: t('nav.ingresses'), href: '/network/ingresses' },
        { label: t('nav.networkPolicies'), href: '/network/network-policies' },
      ],
    },
    {
      label: t('nav.storage'),
      icon: <HardDrive className="h-4 w-4" />,
      items: [
        { label: t('nav.persistentVolumes'), href: '/storage/persistent-volumes' },
        { label: t('nav.persistentVolumeClaims'), href: '/storage/persistent-volume-claims' },
        { label: t('nav.storageClasses'), href: '/storage/storage-classes' },
      ],
    },
    {
      label: t('nav.configuration'),
      icon: <Settings className="h-4 w-4" />,
      items: [
        { label: t('nav.configmaps'), href: '/configuration/configmaps' },
        { label: t('nav.secrets'), href: '/configuration/secrets' },
      ],
    },
    {
      label: t('nav.accessControl'),
      icon: <Shield className="h-4 w-4" />,
      items: [
        { label: t('nav.users'), href: '/access/users' },
        { label: t('nav.roles'), href: '/access/roles' },
      ],
    },
    {
      label: t('nav.monitoring'),
      icon: <Activity className="h-4 w-4" />,
      items: [
        { label: t('nav.monitoringOverview'), href: '/monitoring' },
        { label: t('nav.dashboards'), href: '/monitoring/dashboards' },
        { label: t('nav.alertRules'), href: '/monitoring/alert-rules' },
        { label: t('nav.activeAlerts'), href: '/monitoring/alerts' },
      ],
    },
    {
      label: t('nav.notifications'),
      icon: <Bell className="h-4 w-4" />,
      items: [
        { label: t('nav.notificationChannels'), href: '/notifications/channels' },
        { label: t('nav.notificationSubscriptions'), href: '/notifications/subscriptions' },
      ],
    },
    {
      label: t('nav.devops'),
      icon: <GitBranch className="h-4 w-4" />,
      items: [
        { label: t('nav.pipelines'), href: '/devops/pipelines' },
        { label: t('nav.gitRepositories'), href: '/devops/git-repositories' },
        { label: t('nav.argocd'), href: '/devops/argocd' },
      ],
    },
    {
      label: t('nav.appstore'),
      icon: <Package className="h-4 w-4" />,
      items: [
        { label: t('nav.catalog'), href: '/appstore' },
        { label: t('nav.installedApps'), href: '/appstore/releases' },
        { label: t('nav.chartRepositories'), href: '/appstore/repositories' },
      ],
    },
    {
      label: t('nav.edge'),
      icon: <Radio className="h-4 w-4" />,
      items: [
        { label: t('nav.edgeNodes'), href: '/edge/nodes' },
        { label: t('nav.devices'), href: '/edge/devices' },
        { label: t('nav.deviceModels'), href: '/edge/device-models' },
      ],
    },
  ];

  if (sidebarCollapsed) {
    return (
      <div className="flex h-full w-[var(--sidebar-collapsed-width)] flex-col border-r border-[hsl(var(--border))] bg-[hsl(var(--card))]">
        <div className="flex h-[var(--header-height)] items-center justify-center border-b border-[hsl(var(--border))]">
          <Button variant="ghost" size="icon" onClick={toggleSidebar}>
            <PanelLeft className="h-4 w-4" />
          </Button>
        </div>
        <nav className="flex flex-col items-center gap-2 p-2">
          <Link to="/dashboard">
            <Button
              variant={location.pathname === '/dashboard' ? 'secondary' : 'ghost'}
              size="icon"
            >
              <LayoutDashboard className="h-4 w-4" />
            </Button>
          </Link>
          <Link to="/clusters">
            <Button
              variant={location.pathname.startsWith('/clusters') ? 'secondary' : 'ghost'}
              size="icon"
            >
              <Server className="h-4 w-4" />
            </Button>
          </Link>
          <Link to="/workspaces">
            <Button
              variant={location.pathname.startsWith('/workspaces') ? 'secondary' : 'ghost'}
              size="icon"
            >
              <Layers className="h-4 w-4" />
            </Button>
          </Link>
        </nav>
      </div>
    );
  }

  return (
    <div className="flex h-full w-[var(--sidebar-width)] flex-col border-r border-[hsl(var(--border))] bg-[hsl(var(--card))]">
      <div className="flex h-[var(--header-height)] items-center justify-between border-b border-[hsl(var(--border))] px-4">
        <Link to="/" className="text-lg font-bold">
          KubeManager
        </Link>
        <Button variant="ghost" size="icon" onClick={toggleSidebar}>
          <PanelLeftClose className="h-4 w-4" />
        </Button>
      </div>
      <ScrollArea className="flex-1">
        <nav className="flex flex-col gap-1 p-3">
          <SidebarLink
            href="/dashboard"
            icon={<LayoutDashboard className="h-4 w-4" />}
            label={t('nav.dashboard')}
            active={location.pathname === '/dashboard'}
          />
          <SidebarLink
            href="/clusters"
            icon={<Server className="h-4 w-4" />}
            label={t('nav.clusters')}
            active={location.pathname.startsWith('/clusters')}
          />
          <SidebarLink
            href="/workspaces"
            icon={<Layers className="h-4 w-4" />}
            label={t('nav.workspaces')}
            active={location.pathname.startsWith('/workspaces')}
          />
          <SidebarLink
            href="/audit-logs"
            icon={<FileText className="h-4 w-4" />}
            label={t('nav.auditLogs')}
            active={location.pathname.startsWith('/audit-logs')}
          />

          {navGroups.map((group) => (
            <SidebarGroup key={group.label} group={group} currentPath={location.pathname} />
          ))}
        </nav>
      </ScrollArea>
    </div>
  );
}

type SidebarLinkProps = {
  href: string;
  icon: React.ReactNode;
  label: string;
  active: boolean;
};

function SidebarLink({ href, icon, label, active }: SidebarLinkProps) {
  return (
    <Link
      to={href}
      className={cn(
        'flex items-center gap-3 rounded-md px-3 py-2 text-sm transition-colors',
        active
          ? 'bg-[hsl(var(--accent))] text-[hsl(var(--accent-foreground))] font-medium'
          : 'text-[hsl(var(--muted-foreground))] hover:bg-[hsl(var(--accent))] hover:text-[hsl(var(--accent-foreground))]',
      )}
    >
      {icon}
      {label}
    </Link>
  );
}

type SidebarGroupProps = {
  group: NavGroup;
  currentPath: string;
};

function SidebarGroup({ group, currentPath }: SidebarGroupProps) {
  const isActive = group.items.some((item) => currentPath.startsWith(item.href));
  const [open, setOpen] = useState(isActive || (group.defaultOpen ?? false));

  return (
    <Collapsible open={open} onOpenChange={setOpen}>
      <CollapsibleTrigger asChild>
        <button
          className={cn(
            'flex w-full items-center gap-3 rounded-md px-3 py-2 text-sm transition-colors',
            isActive
              ? 'text-[hsl(var(--foreground))] font-medium'
              : 'text-[hsl(var(--muted-foreground))] hover:bg-[hsl(var(--accent))] hover:text-[hsl(var(--accent-foreground))]',
          )}
        >
          {group.icon}
          <span className="flex-1 text-left">{group.label}</span>
          {open ? <ChevronDown className="h-3 w-3" /> : <ChevronRight className="h-3 w-3" />}
        </button>
      </CollapsibleTrigger>
      <CollapsibleContent>
        <div className="ml-4 flex flex-col gap-1 border-l border-[hsl(var(--border))] pl-3">
          {group.items.map((item) => (
            <Link
              key={item.href}
              to={item.href}
              className={cn(
                'rounded-md px-3 py-1.5 text-sm transition-colors',
                currentPath.startsWith(item.href)
                  ? 'bg-[hsl(var(--accent))] text-[hsl(var(--accent-foreground))] font-medium'
                  : 'text-[hsl(var(--muted-foreground))] hover:bg-[hsl(var(--accent))] hover:text-[hsl(var(--accent-foreground))]',
              )}
            >
              {item.label}
            </Link>
          ))}
        </div>
      </CollapsibleContent>
    </Collapsible>
  );
}
