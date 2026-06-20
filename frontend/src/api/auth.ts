import { api } from './client';
import type { AuthTokens, AuthUser } from '../types';

export async function login(email: string, password: string): Promise<{ user: AuthUser } & AuthTokens> {
  const { data } = await api.post('/api/auth/login', { email, password });
  return normalizeAuthResponse(data);
}

export async function register(name: string, email: string, password: string): Promise<{ user: AuthUser } & AuthTokens> {
  const { data } = await api.post('/api/auth/register', { name, email, password });
  return normalizeAuthResponse(data);
}

export async function refresh(refreshToken: string): Promise<{ user: AuthUser } & AuthTokens> {
  const { data } = await api.post('/api/auth/refresh', { refreshToken });
  return normalizeAuthResponse(data);
}

export async function logout(accessToken: string) {
  await api.post('/api/auth/logout', { accessToken });
}

function normalizeAuthResponse(data: any) {
  return {
    accessToken: data.accessToken,
    refreshToken: data.refreshToken,
    user: {
      id: data.userId,
      name: data.name,
      email: data.email,
      storageQuota: 0,
      storageUsed: 0
    }
  };
}
