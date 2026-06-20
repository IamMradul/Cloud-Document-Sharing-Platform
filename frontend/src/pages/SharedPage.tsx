import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { FilePreviewPanel } from '../components/FilePreviewPanel';
import { getFileContent, getFileMetadata, getSharedWithMe } from '../api/files';
import { Card, Input, Select } from '../components/ui';
import type { FileItem } from '../types';

export default function SharedPage() {
  const [selectedFile, setSelectedFile] = useState<FileItem | null>(null);
  const [loadingFileId, setLoadingFileId] = useState<string | null>(null);
  const query = useQuery({ queryKey: ['shared-with-me'], queryFn: getSharedWithMe });

  async function openSharedFile(fileId: string) {
    setLoadingFileId(fileId);
    try {
      const metadata = await getFileMetadata(fileId);
      setSelectedFile(metadata);
    } catch (error: any) {
      const message = error?.response?.data?.message || 'Failed to open shared file';
      alert(message);
      console.error('Open shared file error:', error);
    } finally {
      setLoadingFileId(null);
    }
  }

  async function downloadSharedFile(fileId: string, fileName: string) {
    try {
      const blob = await getFileContent(fileId);
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement('a');
      anchor.href = url;
      anchor.download = fileName;
      anchor.click();
      URL.revokeObjectURL(url);
    } catch (error: any) {
      const message = error?.response?.data?.message || 'Failed to download shared file';
      alert(message);
      console.error('Download shared file error:', error);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-semibold text-white">Shared With Me</h1>
        <p className="mt-2 text-slate-400">Files shared by teammates and collaborators.</p>
      </div>
      <Card>
        <div className="grid gap-3 md:grid-cols-3">
          <Input placeholder="Filter by sharer" />
          <Select defaultValue="">
            <option value="">Permission</option>
            <option>Viewer</option>
            <option>Editor</option>
          </Select>
          <Input placeholder="Date range" />
        </div>
      </Card>
      <div className="grid gap-4">
        {query.data?.map((item) => (
          <Card key={item.fileId} className="hover:border-aurora-400/40">
            <div className="flex items-center justify-between">
              <div>
                <div className="text-lg font-medium text-white">{item.fileName}</div>
                <div className="mt-1 text-sm text-slate-400">Shared by {item.sharedBy}</div>
              </div>
              <div className="flex items-center gap-3">
                <button className="text-sm text-slate-300 hover:text-white" onClick={() => openSharedFile(item.fileId)}>
                  {loadingFileId === item.fileId ? 'Opening...' : 'Open'}
                </button>
                <button className="text-sm text-slate-300 hover:text-white" onClick={() => downloadSharedFile(item.fileId, item.fileName)}>
                  Download
                </button>
                <div className="text-sm text-aurora-400">{item.role}</div>
              </div>
            </div>
          </Card>
        ))}
      </div>
      <FilePreviewPanel file={selectedFile} onClose={() => setSelectedFile(null)} />
    </div>
  );
}
