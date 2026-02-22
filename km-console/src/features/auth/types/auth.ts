export type LoginRequest = {
  username: string;
  password: string;
};

export type LoginResponse = {
  accessToken: string;
  refreshToken: string;
  user: User;
};

export type TokenResponse = {
  accessToken: string;
  refreshToken: string;
};

export type User = {
  id: number;
  username: string;
  email: string;
  displayName: string;
  roles: string[];
  status?: string;
  lastLoginAt?: string;
  createdAt?: string;
};
