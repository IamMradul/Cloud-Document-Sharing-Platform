import { useDropzone } from 'react-dropzone';
import { UploadCloud } from 'lucide-react';
import { Card } from './ui';

export function FileUploader({ onDrop }: { onDrop: (files: File[]) => void }) {
  const { getRootProps, getInputProps, isDragActive } = useDropzone({ onDrop, multiple: true });

  return (
    <Card className={`border-dashed ${isDragActive ? 'border-aurora-400 bg-aurora-400/10' : 'border-white/15'}`}>
      <div {...getRootProps()} className="cursor-pointer rounded-2xl p-6 text-center">
        <input {...getInputProps()} />
        <UploadCloud className="mx-auto text-aurora-400" size={40} />
        <div className="mt-4 text-lg font-medium text-white">Drag and drop files here</div>
        <div className="mt-2 text-sm text-slate-400">or click to browse your device</div>
      </div>
    </Card>
  );
}
