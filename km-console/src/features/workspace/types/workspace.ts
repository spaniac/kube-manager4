export type WorkspaceStatus = 'ACTIVE' | 'SUSPENDED' | 'DELETED';

export type WorkspaceMemberRole = 'WORKSPACE_ADMIN' | 'WORKSPACE_MEMBER' | 'WORKSPACE_VIEWER';

export type WorkspaceInfo = {
  id: number;
  name: string;
  displayName: string;
  description?: string;
  ownerId: number;
  status: WorkspaceStatus;
  createdAt: string;
  updatedAt: string;
};

export type WorkspaceMember = {
  id: number;
  workspaceId: number;
  userId: number;
  roleId: number;
  joinedAt: string;
};

export type NamespaceBinding = {
  id: number;
  workspaceId: number;
  clusterId: number;
  namespace: string;
  isManaged: boolean;
  createdAt: string;
};

export type WorkspaceQuota = {
  id: number;
  workspaceId: number;
  cpuLimit?: string;
  memoryLimit?: string;
  podLimit?: number;
  namespaceLimit: number;
  storageLimit?: string;
  createdAt: string;
  updatedAt: string;
};

export type CreateWorkspaceRequest = {
  name: string;
  displayName?: string;
  description?: string;
  ownerId?: number;
};

export type UpdateWorkspaceRequest = {
  displayName?: string;
  description?: string;
};

export type AddMemberRequest = {
  userId: number;
  roleId: number;
};

export type BindNamespaceRequest = {
  clusterId: number;
  namespace: string;
};

export type SetQuotaRequest = {
  cpuLimit?: string;
  memoryLimit?: string;
  podLimit?: number;
  namespaceLimit: number;
  storageLimit?: string;
};
