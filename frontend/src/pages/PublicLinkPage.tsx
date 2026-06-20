import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Download, FileText } from 'lucide-react';
import { Document, Page, pdfjs } from 'react-pdf';
import { Button, Card } from '../components/ui';
import { formatBytes, formatDate, getFileKind } from '../utils';
import { getPublicLinkContent, getPublicLinkMetadata } from '../api/files';
import type { FileItem } from '../types';

pdfjs.GlobalWorkerOptions.workerSrc = new URL('pdfjs-dist/build/pdf.worker.min.mjs', import.meta.url).toString();

export default function PublicLinkPage() {
  const { token } = useParams<{ token: string }>();
  const [fileUrl, setFileUrl] = useState<string | null>(null);

  const metadataQuery = useQuery({
    queryKey: ['public-link-metadata', token],
    queryFn: () => getPublicLinkMetadata(token ?? ''),
    enabled: Boolean(token)
  });

  useEffect(() => {
    if (!token) return;
    let active = true;

    getPublicLinkContent(token)
      .then((blob) => {
        if (!active) return;
        setFileUrl(URL.createObjectURL(blob));
      })
      .catch((error) => {
        console.error('Public link content error:', error);
      });

    return () => {
      active = false;
      if (fileUrl) URL.revokeObjectURL(fileUrl);
    };
  }, [token]);

  useEffect(() => {
    return () => {
      if (fileUrl) URL.revokeObjectURL(fileUrl);
    };
  }, [fileUrl]);

  if (!token) {
    return <div className="p-6 text-white">Missing public link token.</div>;
  }

  if (metadataQuery.isLoading) {
    return <div className="p-6 text-white">Loading public file...</div>;
  }

  if (metadataQuery.isError || !metadataQuery.data) {
    return <div className="p-6 text-red-400">This public link is invalid or expired.</div>;
  }

  const file = metadataQuery.data as FileItem;
  const kind = getFileKind(file.mimeType);

  function downloadFile() {
    if (!fileUrl) return;
    const anchor = document.createElement('a');
    anchor.href = fileUrl;
    anchor.download = file.name;
    anchor.click();
  }

  return (
    <div className="min-h-screen bg-mesh px-4 py-8 text-slate-100">
      <div className="mx-auto max-w-4xl space-y-6">
        <div>
          <p className="text-xs uppercase tracking-[0.28em] text-slate-400">Public Link</p>
          <h1 className="mt-2 text-3xl font-semibold text-white">{file.name}</h1>
          <p className="mt-2 text-slate-400">Shared file preview and download</p>
        </div>

        <Card>
          <div className="grid gap-3 text-sm text-slate-300 sm:grid-cols-2">
            <div>Size: {formatBytes(file.size)}</div>
            <div>Type: {file.mimeType}</div>
            <div>Created: {formatDate(file.createdAt)}</div>
            <div>Owner: {file.ownerId}</div>
          </div>
        </Card>

        <Card className="min-h-[420px] overflow-auto bg-ink-900/40">
          {!fileUrl ? (
            <div className="flex h-[360px] items-center justify-center text-slate-400">
              <FileText size={56} />
            </div>
          ) : kind === 'image' ? (
            <div className="flex justify-center">
              <img src={fileUrl} alt={file.name} className="max-h-[720px] w-full object-contain rounded-lg" />
            </div>
          ) : kind === 'pdf' ? (
            <Document file={fileUrl}>
              <Page pageNumber={1} />
            </Document>
          ) : (
            <div className="flex h-[360px] items-center justify-center text-slate-400">
              <FileText size={56} />
            </div>
          )}
        </Card>

        <Button className="w-full justify-center" onClick={downloadFile} disabled={!fileUrl}>
          <Download size={16} />
          Download
        </Button>
      </div>
    </div>
  );
}