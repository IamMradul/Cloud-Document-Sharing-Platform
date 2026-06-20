package com.clouddocs.folder;

import java.util.UUID;

record CreateFolderRequest(String name, UUID parentId) {}
record RenameFolderRequest(String name) {}
record MoveRequest(UUID fileId, UUID folderId, UUID targetFolderId) {}
record FolderResponse(String id, String name, UUID parentId) {}
