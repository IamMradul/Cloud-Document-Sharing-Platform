import { api } from './client';
import type { ActivityItem, FileItem, FolderItem, ShareItem } from '../types';

export async function getFiles(params: { folderId?: string | null; deleted?: boolean; q?: string; page?: number; size?: number; sort?: string }) {
  const { data } = await api.get('/api/files', { params });
  return data;
}

export async function getFileMetadata(fileId: string) {
  const { data } = await api.get(`/api/files/${fileId}`);
  return data as FileItem;
}

export async function getFileContent(fileId: string) {
  const { data } = await api.get(`/api/files/${fileId}/download`, { responseType: 'blob' });
  return data as Blob;
}

export async function getPublicLinkMetadata(token: string) {
  const { data } = await api.get(`/api/public-links/${token}`);
  return data as FileItem;
}

export async function getPublicLinkContent(token: string) {
  const { data } = await api.get(`/api/public-links/${token}/download`, { responseType: 'blob' });
  return data as Blob;
}

export async function uploadFiles(files: File[], folderId?: string | null, onProgress?: (name: string, progress: number) => void) {
  const formData = new FormData();
  files.forEach((file) => formData.append('files', file));
  if (folderId) formData.append('folderId', folderId);
  const { data } = await api.post('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (event) => {
      const progress = event.total ? Math.round((event.loaded / event.total) * 100) : 0;
      files.forEach((file) => onProgress?.(file.name, progress));
    }
  });
  return data;
}

export async function getFolders() {
  const { data } = await api.get('/api/folders');
  return data as FolderItem[];
}

export async function createFolder(name: string, parentId?: string | null) {
  const { data } = await api.post('/api/folders', { name, parentId });
  return data;
}

export async function renameFolder(folderId: string, name: string) {
  const { data } = await api.put(`/api/folders/${folderId}`, { name });
  return data;
}

export async function deleteFolder(folderId: string) {
  await api.delete(`/api/folders/${folderId}`);
}

export async function moveItem(payload: { fileId?: string; folderId?: string; targetFolderId?: string | null }) {
  await api.post('/api/folders/move', payload);
}

export async function shareFile(fileId: string, email: string, role: ShareItem['role']) {
  const { data } = await api.post(`/api/shares/${fileId}/share`, { email, role });
  return data;
}

export async function generatePublicLink(fileId: string, expiryDays: number) {
  const { data } = await api.post(`/api/shares/${fileId}/link`, { expiryDays });
  return data;
}

export async function getSharedWithMe() {
  const { data } = await api.get('/api/shares/shared-with-me');
  return data as Array<{ fileId: string; fileName: string; sharedBy: string; role: string }>;
}

export async function getActivity() {
  const { data } = await api.get('/api/activity');
  return data as ActivityItem[];
}
