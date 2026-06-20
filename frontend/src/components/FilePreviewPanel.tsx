import { Download, FileText, X, Share2, Link as LinkIcon, Copy, Check } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { Document, Page, pdfjs } from 'react-pdf';
import { useEffect, useState } from 'react';
import { shareFile, generatePublicLink } from '../api/files';
import { getFileContent } from '../api/files';
import { useAuthStore } from '../store/authStore';
import { Button, Card, Input } from './ui';
import { formatBytes, formatDate, getFileKind } from '../utils';
import type { FileItem } from '../types';

pdfjs.GlobalWorkerOptions.workerSrc = new URL('pdfjs-dist/build/pdf.worker.min.mjs', import.meta.url).toString();

export function FilePreviewPanel({ file, onClose }: { file: FileItem | null; onClose: () => void }) {
  const [shareEmail, setShareEmail] = useState('');
  const [shareRole, setShareRole] = useState<'VIEWER' | 'EDITOR'>('VIEWER');
  const [publicLink, setPublicLink] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);
  const [sharing, setSharing] = useState(false);
  const currentUser = useAuthStore((state) => state.user);

  const fileId = file?.id ?? '';
  const kind = file ? getFileKind(file.mimeType) : null;
  const contentQuery = useQuery({
    queryKey: ['file-content', fileId],
    queryFn: async () => {
      const blob = await getFileContent(fileId);
      return URL.createObjectURL(blob);
    },
    enabled: Boolean(fileId),
    staleTime: Infinity
  });

  useEffect(() => {
    return () => {
      if (contentQuery.data) {
        URL.revokeObjectURL(contentQuery.data);
      }
    };
  }, [contentQuery.data]);

  if (!file) return null;

  async function handleShare() {
    if (!shareEmail) {
      alert('Please enter an email address');
      return;
    }
    if (currentUser && currentUser.id !== file.ownerId) {
      alert('Only the file owner can share this file.');
      return;
    }
    setSharing(true);
    try {
      await shareFile(file.id, shareEmail, shareRole);
      setShareEmail('');
      alert('File shared successfully!');
    } catch (error: any) {
      const message = error?.response?.data?.message || 'Failed to share file';
      alert(message);
      console.error('Share error:', error);
    } finally {
      setSharing(false);
    }
  }

  async function handleCreatePublicLink() {
    if (currentUser && currentUser.id !== file.ownerId) {
      alert('Only the file owner can create a public link.');
      return;
    }
    setSharing(true);
    try {
      const data = await generatePublicLink(file.id, 30);
      const link = `${window.location.origin}/public/${data.token}`;
      setPublicLink(link);
    } catch (error: any) {
      const message = error?.response?.data?.message || 'Failed to create public link';
      alert(message);
      console.error('Public link error:', error);
    } finally {
      setSharing(false);
    }
  }

  function copyToClipboard() {
    if (publicLink) {
      navigator.clipboard.writeText(publicLink);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  }

  function downloadCurrentFile() {
    if (!contentQuery.data) return;
    const anchor = document.createElement('a');
    anchor.href = contentQuery.data;
    anchor.download = file.name;
    anchor.click();
  }

  return (
    <div className="fixed inset-y-0 right-0 z-30 w-full max-w-xl border-l border-white/10 bg-ink-900/95 p-4 shadow-2xl backdrop-blur-xl overflow-y-auto">
      <div className="flex items-center justify-between">
        <div>
          <div className="text-xs uppercase tracking-[0.24em] text-slate-400">Preview</div>
          <div className="mt-2 text-xl font-semibold text-white">{file.name}</div>
        </div>
        <button className="rounded-full border border-white/10 p-2 text-slate-300 hover:bg-white/5" onClick={onClose}>
          <X size={18} />
        </button>
      </div>

      <div className="mt-4 grid gap-3">
        <Card>
          <div className="grid grid-cols-2 gap-3 text-sm text-slate-300">
            <div>Size: {formatBytes(file.size)}</div>
            <div>Type: {file.mimeType}</div>
            <div>Created: {formatDate(file.createdAt)}</div>
            <div>Owner: {file.ownerId}</div>
          </div>
        </Card>

        <Card className="min-h-[360px] overflow-auto bg-ink-900/40">
          {contentQuery.isLoading ? (
            <div className="flex h-[320px] items-center justify-center text-slate-400">
              <div>Loading...</div>
            </div>
          ) : contentQuery.isError ? (
            <div className="flex h-[320px] items-center justify-center text-red-400">
              <div>Error loading preview</div>
            </div>
          ) : kind === 'image' && contentQuery.data ? (
            <div className="flex justify-center items-center">
              <img src={contentQuery.data} alt={file.name} className="max-h-[640px] w-full object-contain rounded-lg" />
            </div>
          ) : kind === 'pdf' && contentQuery.data ? (
            <div>
              <Document file={contentQuery.data}>
                <Page pageNumber={1} />
              </Document>
            </div>
          ) : (
            <div className="flex h-[320px] items-center justify-center text-slate-400">
              <FileText size={56} />
            </div>
          )}
        </Card>

        <Button className="justify-center bg-white/10 text-white hover:bg-white/15" onClick={downloadCurrentFile} disabled={!contentQuery.data}>
          <Download size={16} />
          Download
        </Button>

        {/* Share with Email */}
        <Card>
          <div className="text-sm font-semibold text-white flex items-center gap-2">
            <Share2 size={16} />
            Share with Email
          </div>
          <div className="mt-3 space-y-2">
            <Input placeholder="Enter email address" value={shareEmail} onChange={(e) => setShareEmail(e.target.value)} />
            <select value={shareRole} onChange={(e) => setShareRole(e.target.value as 'VIEWER' | 'EDITOR')} className="w-full rounded-xl border border-white/10 bg-ink-900/60 px-3 py-2 text-sm text-slate-100">
              <option value="VIEWER">Viewer (read-only)</option>
              <option value="EDITOR">Editor (can edit)</option>
            </select>
            <Button className="w-full" onClick={handleShare} disabled={sharing || !shareEmail || (currentUser?.id !== file.ownerId)}>
              {sharing ? 'Sharing...' : 'Share'}
            </Button>
          </div>
        </Card>

        {/* Public Link */}
        <Card>
          <div className="text-sm font-semibold text-white flex items-center gap-2">
            <LinkIcon size={16} />
            Public Link
          </div>
          <div className="mt-3">
            {publicLink ? (
              <div className="space-y-2">
                <div className="rounded-xl border border-white/10 bg-ink-900/60 px-3 py-2 text-xs text-slate-300 break-all">{publicLink}</div>
                <Button className="w-full justify-center" onClick={copyToClipboard}>
                  {copied ? <Check size={16} /> : <Copy size={16} />}
                  {copied ? 'Copied!' : 'Copy Link'}
                </Button>
              </div>
            ) : (
              <Button className="w-full" onClick={handleCreatePublicLink} disabled={sharing || (currentUser?.id !== file.ownerId)}>
                {sharing ? 'Creating...' : 'Create Public Link (30 days)'}
              </Button>
            )}
          </div>
        </Card>
      </div>
    </div>
  );
}
