import { useQuery } from '@tanstack/react-query';
import { getActivity, getFiles, getSharedWithMe } from '../api/files';
import { getStorageUsage } from '../api/users';
import { Card } from '../components/ui';
import { StatCard } from '../components/StatCard';
import { formatBytes, formatDate } from '../utils';

export default function DashboardPage() {
  const storageQuery = useQuery({ queryKey: ['storage'], queryFn: getStorageUsage });
  const filesQuery = useQuery({ queryKey: ['files', 'dashboard'], queryFn: () => getFiles({ page: 0, size: 5 }) });
  const sharedQuery = useQuery({ queryKey: ['shared'], queryFn: getSharedWithMe });
  const activityQuery = useQuery({ queryKey: ['activity'], queryFn: getActivity });

  const totalFiles = filesQuery.data?.totalElements ?? 0;
  const storage = storageQuery.data;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-semibold text-white">Dashboard</h1>
        <p className="mt-2 text-slate-400">Track storage, recent files, and collaboration activity.</p>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <StatCard label="Total files" value={String(totalFiles)} hint="All documents in your account" />
        <StatCard label="Shared with me" value={String(sharedQuery.data?.length ?? 0)} hint="Incoming collaboration items" />
        <StatCard label="Storage used" value={formatBytes(storage?.usedBytes ?? 0)} hint={storage ? `${Math.round((storage.usedBytes / storage.quotaBytes) * 100)}% of quota used` : 'Loading usage'} />
      </div>

      <div className="grid gap-6 xl:grid-cols-[2fr_1fr]">
        <Card>
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-semibold text-white">Recent documents</h2>
          </div>
          <div className="mt-4 space-y-3">
            {filesQuery.data?.content?.map((file: any) => (
              <div key={file.id} className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-4 py-3">
                <div>
                  <div className="font-medium text-white">{file.name}</div>
                  <div className="text-xs text-slate-400">{formatDate(file.updatedAt)}</div>
                </div>
                <div className="text-sm text-slate-300">{formatBytes(file.size)}</div>
              </div>
            ))}
          </div>
        </Card>

        <Card>
          <h2 className="text-lg font-semibold text-white">Activity</h2>
          <div className="mt-4 space-y-3">
            {activityQuery.data?.slice(0, 6).map((activity) => (
              <div key={activity.id} className="rounded-2xl border border-white/10 bg-white/5 p-3 text-sm text-slate-300">
                <div className="font-medium text-white">{activity.action}</div>
                <div className="mt-1 text-xs text-slate-400">{formatDate(activity.createdAt)}</div>
              </div>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
