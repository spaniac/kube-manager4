export type UserListItem = {
  id: number;
  username: string;
  email: string;
  displayName: string;
  avatarUrl?: string;
  status: string;
  lastLoginAt?: string;
  createdAt: string;
  updatedAt?: string;
};

export type Role = {
  id: number;
  name: string;
  scope: string;
  displayName: string;
  description?: string;
  permissions: string[];
  isSystem: boolean;
  createdAt: string;
  updatedAt?: string;
};
