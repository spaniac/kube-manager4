import type { User } from '@/features/auth/types/auth';

export type UserListItem = User & {
  status: string;
  lastLoginAt?: string;
  createdAt: string;
};

export type Role = {
  id: number;
  name: string;
  displayName: string;
  description?: string;
  permissions: string[];
  isSystem: boolean;
  createdAt: string;
};
