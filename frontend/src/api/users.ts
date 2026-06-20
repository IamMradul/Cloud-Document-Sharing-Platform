import { api } from './client';
import type { AuthUser } from '../types';

export async function getMe() {
  const { data } = await api.get('/api/users/me');
  return data as AuthUser;
}

export async function updateMe(payload: { name?: string; avatarUrl?: string; password?: string }) {
  const { data } = await api.put('/api/users/me', payload);
  return data as AuthUser;
}

export async function getStorageUsage() {
  const { data } = await api.get('/api/users/me/storage');
  return data as { quotaBytes: number; usedBytes: number; freeBytes: number };
}
