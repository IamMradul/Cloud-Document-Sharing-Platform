import { useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { FolderPlus, Grid2X2, List, Trash2 } from 'lucide-react';
import { getFiles, getFolders, uploadFiles } from '../api/files';
import { Button, Card } from '../components/ui';
import { FileUploader } from '../components/FileUploader';
import { FilePreviewPanel } from '../components/FilePreviewPanel';
import { formatBytes, formatDate } from '../utils';
import type { FileItem } from '../types';

export default function DocumentsPage() {
  const [view, setView] = useState<'grid' | 'list'>('grid');
  const [selectedFile, setSelectedFile] = useState<FileItem | null>(null);
  const [uploading, setUploading] = useState<Record<string, number>>({});

  const filesQuery = useQuery({ 
    queryKey: ['files'], 
    queryFn: () => {
      console.log('Fetching files...');
      return getFiles({ page: 0, size: 50, deleted: false });
    }
  });
  const foldersQuery = useQuery({ queryKey: ['folders'], queryFn: getFolders });

  const files = filesQuery.data?.content ?? [];
  const folderCount = foldersQuery.data?.length ?? 0;

  console.log('Files loaded:', files);
  console.log('Selected file:', selectedFile);

  async function handleUpload(fileList: File[]) {
    await uploadFiles(fileList, null, (name, progress) => setUploading((current) => ({ ...current, [name]: progress })));
    await filesQuery.refetch();
  }

  const uploadRows = useMemo(() => Object.entries(uploading), [uploading]);

  if (filesQuery.isLoading) return <div className="text-white">Loading files...</div>;
  if (filesQuery.isError) return <div className="text-red-400">Error loading files: {String(filesQuery.error)}</div>;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-semibold text-white">My Documents</h1>
          <p className="mt-2 text-slate-400">Folders, file grid/list, sorting, and upload queue in one place.</p>
        </div>
        <div className="flex gap-2">
          <Button className={view === 'grid' ? '' : 'bg-white/10 text-white'} onClick={() => setView('grid')}><Grid2X2 size={16} /></Button>
          <Button className={view === 'list' ? '' : 'bg-white/10 text-white'} onClick={() => setView('list')}><List size={16} /></Button>
        </div>
      </div>

      <div className="grid gap-6 xl:grid-cols-[280px_1fr]">
        <Card>
          <div className="flex items-center justify-between">
            <h2 className="font-semibold text-white">Folders</h2>
            <Button className="bg-white/10 text-white"><FolderPlus size={16} /></Button>
          </div>
          <div className="mt-4 space-y-2 text-sm text-slate-300">
            <div className="rounded-xl bg-white/5 px-3 py-2">Root</div>
            {foldersQuery.data?.map((folder) => (
              <div key={folder.id} className="rounded-xl px-3 py-2 hover:bg-white/5">{folder.name}</div>
            ))}
          </div>
          <div className="mt-4 text-xs text-slate-400">{folderCount} folders total</div>
        </Card>

        <div className="space-y-6">
          <FileUploader onDrop={handleUpload} />
          {!!uploadRows.length && (
            <Card>
              <div className="text-lg font-semibold text-white">Upload queue</div>
              <div className="mt-4 space-y-3">
                {uploadRows.map(([name, progress]) => (
                  <div key={name}>
                    <div className="flex justify-between text-sm text-slate-300"><span>{name}</span><span>{progress}%</span></div>
                    <div className="mt-2 h-2 overflow-hidden rounded-full bg-white/10"><div className="h-full rounded-full bg-aurora-500 transition-all" style={{ width: `${progress}%` }} /></div>
                  </div>
                ))}
              </div>
            </Card>
          )}

          <div className={view === 'grid' ? 'grid gap-4 sm:grid-cols-2 xl:grid-cols-3' : 'space-y-3'}>
            {files && files.length > 0 ? (
              files.map((file: any) => (
                <div key={file.id} onClick={() => {
                  console.log('File clicked:', file);
                  setSelectedFile(file);
                }}>
                  <Card className="cursor-pointer hover:border-aurora-400/40 transition-colors">
                    <div className={view === 'grid' ? '' : 'flex items-center justify-between gap-4'}>
                      <div>
                        <div className="font-medium text-white">{file.name}</div>
                        <div className="mt-1 text-xs text-slate-400">{file.mimeType}</div>
                      </div>
                      <div className="mt-4 text-sm text-slate-300">{formatBytes(file.size)}</div>
                      <div className="mt-2 text-xs text-slate-500">{formatDate(file.updatedAt)}</div>
                    </div>
                  </Card>
                </div>
              ))
            ) : (
              <div className="text-slate-400 py-8">No files uploaded yet. Drag files here or click to browse.</div>
            )}
          </div>
        </div>
      </div>

      <FilePreviewPanel file={selectedFile} onClose={() => setSelectedFile(null)} />
    </div>
  );
}
