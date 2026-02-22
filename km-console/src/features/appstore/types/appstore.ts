export type AppCategory =
  | 'DATABASE'
  | 'MESSAGING'
  | 'MONITORING'
  | 'NETWORKING'
  | 'STORAGE'
  | 'SECURITY'
  | 'CI_CD'
  | 'OTHER';

export type ReleaseStatus =
  | 'DEPLOYED'
  | 'PENDING_INSTALL'
  | 'PENDING_UPGRADE'
  | 'PENDING_ROLLBACK'
  | 'UNINSTALLING'
  | 'FAILED'
  | 'SUPERSEDED';

export type RepoType = 'HELM' | 'OCI';

export type SyncStatus = 'SYNCED' | 'SYNCING' | 'FAILED' | 'PENDING';

export type AppTemplate = {
  id: number;
  chartRepoId: number;
  chartName: string;
  displayName: string;
  description: string;
  iconUrl?: string;
  category: AppCategory;
  homeUrl?: string;
  sourceUrls?: string[];
  keywords?: string[];
  isFeatured: boolean;
  createdAt: string;
  updatedAt: string;
};

export type AppVersion = {
  id: number;
  templateId: number;
  chartVersion: string;
  appVersion: string;
  readme?: string;
  valuesYaml?: string;
  valuesSchema?: string;
  chartUrl?: string;
  digest: string;
  isLatest: boolean;
  createdAt: string;
};

export type AppDetail = {
  id: number;
  chartName: string;
  displayName: string;
  description: string;
  iconUrl?: string;
  category: AppCategory;
  readme?: string;
  versions: AppVersion[];
  chartRepoId: number;
  maintainers: string[];
  keywords: string[];
  createdAt: string;
  updatedAt: string;
};

export type AppRelease = {
  id: number;
  releaseName: string;
  chartName: string;
  appVersion: string;
  chartVersion: string;
  clusterId: number;
  namespace: string;
  status: ReleaseStatus;
  valuesOverride?: string;
  notes?: string;
  revision: number;
  installedAt: string;
  updatedAt: string;
};

export type CreateReleaseRequest = {
  releaseName: string;
  chartName: string;
  chartVersion: string;
  clusterId: number;
  namespace: string;
  values?: string;
};

export type UpdateReleaseRequest = {
  chartVersion?: string;
  values?: string;
};

export type ChartRepository = {
  id: number;
  name: string;
  url: string;
  repoType: string;
  isEnabled: boolean;
  syncStatus: SyncStatus;
  lastSyncedAt?: string;
  createdAt: string;
  updatedAt: string;
};

export type CreateChartRepositoryRequest = {
  name: string;
  url: string;
  repoType?: string;
  credential?: string;
};

export type CatalogSearchParams = {
  search?: string;
  category?: AppCategory;
  chartRepoId?: number;
  page?: number;
  size?: number;
};
