import { useQuery } from '@tanstack/react-query';
import { getFiles } from '../api/files';
import { Button, Card } from '../components/ui';
import { formatDate } from '../utils';

export default function TrashPage() {
  const query = useQuery({ queryKey: ['trash'], queryFn: () => getFiles({ deleted: true, page: 0, size: 50 }) });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-semibold text-white">Trash</h1>
        <p className="mt-2 text-slate-400">Soft-deleted files, restore or purge them permanently.</p>
      </div>
      <div className="space-y-3">
        {query.data?.content?.map((file: any) => (
          <Card key={file.id}>
            <div className="flex items-center justify-between gap-4">
              <div>
                <div className="font-medium text-white">{file.name}</div>
                <div className="mt-1 text-xs text-slate-400">Deleted on {formatDate(file.updatedAt)}</div>
              </div>
              <div className="flex gap-2">
                <Button className="bg-white/10 text-white">Restore</Button>
                <Button className="bg-red-500/80 text-white hover:bg-red-500">Delete forever</Button>
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
}
