export type PipelineStatus = 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | 'CANCELLED';

export type PipelineType = 'BUILD' | 'DEPLOY' | 'BUILD_AND_DEPLOY';

export type TriggerType = 'MANUAL' | 'WEBHOOK' | 'SCHEDULE';

export type GitProvider = 'GITHUB' | 'GITLAB' | 'BITBUCKET' | 'GITEA';

export type Pipeline = {
  id: number;
  name: string;
  description?: string;
  workspaceId: number;
  clusterId: number;
  namespace: string;
  pipelineType: string;
  gitRepoId: number;
  gitBranch: string;
  pipelineFilePath?: string;
  triggerType: string;
  lastRunStatus?: string;
  lastRunAt?: string;
  isEnabled: boolean;
  createdBy: number;
  createdAt: string;
  updatedAt: string;
};

export type CreatePipelineRequest = {
  name: string;
  description?: string;
  workspaceId: number;
  clusterId: number;
  namespace: string;
  pipelineType?: string;
  triggerType?: string;
  gitRepoId?: number;
  gitBranch?: string;
  pipelineFilePath?: string;
};

export type PipelineRun = {
  id: number;
  pipelineId: number;
  runName: string;
  status: PipelineStatus;
  triggerType: string;
  params?: Record<string, string>;
  startedAt: string;
  completedAt?: string;
  durationSeconds?: number;
  createdBy: number;
};

export type GitRepository = {
  id: number;
  name: string;
  url: string;
  provider: string;
  defaultBranch: string;
  credentialId?: number;
  workspaceId: number;
  lastSyncedAt?: string;
  createdAt: string;
  updatedAt: string;
};

export type CreateGitRepositoryRequest = {
  name: string;
  url: string;
  provider: GitProvider;
  defaultBranch: string;
  credentialId?: number;
};

export type GitCredential = {
  id: number;
  name: string;
  provider: GitProvider;
  type: 'TOKEN' | 'SSH_KEY';
  createdAt: string;
};

export type ArgoCDApplication = {
  id: number;
  name: string;
  workspaceId: number;
  clusterId: number;
  namespace: string;
  argocdName: string;
  gitRepoUrl: string;
  gitPath: string;
  syncStatus: string;
  healthStatus: string;
  lastSyncedAt?: string;
  createdAt: string;
  updatedAt: string;
};
