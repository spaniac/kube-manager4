export type LoginRequest = {
  username: string;
  password: string;
};

export type LoginResponse = {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  tokenType: string;
  user: User;
};

export type TokenResponse = {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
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
