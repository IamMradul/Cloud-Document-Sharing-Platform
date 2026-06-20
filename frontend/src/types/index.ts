export type AuthUser = {
  id: string;
  name: string;
  email: string;
  avatarUrl?: string | null;
  storageQuota: number;
  storageUsed: number;
};

export type AuthTokens = {
  accessToken: string;
  refreshToken: string;
};

export type FileItem = {
  id: string;
  name: string;
  mimeType: string;
  size: number;
  folderId?: string | null;
  ownerId: string;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
};

export type FolderItem = {
  id: string;
  name: string;
  parentId?: string | null;
};

export type ShareItem = {
  id: string;
  fileId: string;
  sharedBy: string;
  sharedWith: string;
  role: 'VIEWER' | 'EDITOR' | 'OWNER';
  createdAt: string;
};

export type ActivityItem = {
  id: string;
  userId: string;
  fileId?: string | null;
  action: string;
  metadata?: string | null;
  createdAt: string;
};
