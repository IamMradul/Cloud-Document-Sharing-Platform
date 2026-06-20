import { useQuery } from '@tanstack/react-query';
import { getMe, getStorageUsage } from '../api/users';
import { Card, Input, Button } from '../components/ui';
import { formatBytes } from '../utils';

export default function SettingsPage() {
  const userQuery = useQuery({ queryKey: ['me'], queryFn: getMe });
  const storageQuery = useQuery({ queryKey: ['storage'], queryFn: getStorageUsage });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-semibold text-white">Profile & Settings</h1>
        <p className="mt-2 text-slate-400">Update your profile, password, and storage preferences.</p>
      </div>
      <Card>
        <div className="grid gap-4 md:grid-cols-2">
          <Input defaultValue={userQuery.data?.name} placeholder="Name" />
          <Input defaultValue={userQuery.data?.avatarUrl ?? ''} placeholder="Avatar URL" />
          <Input defaultValue={userQuery.data?.email} placeholder="Email" disabled />
          <Input placeholder="New password" type="password" />
        </div>
        <div className="mt-6">
          <div className="flex items-center justify-between text-sm text-slate-300">
            <span>Storage usage</span>
            <span>{formatBytes(storageQuery.data?.usedBytes ?? 0)} / {formatBytes(storageQuery.data?.quotaBytes ?? 0)}</span>
          </div>
          <div className="mt-2 h-3 overflow-hidden rounded-full bg-white/10">
            <div className="h-full rounded-full bg-aurora-500" style={{ width: `${Math.min(100, Math.round(((storageQuery.data?.usedBytes ?? 0) / (storageQuery.data?.quotaBytes ?? 1)) * 100))}%` }} />
          </div>
        </div>
        <Button className="mt-6">Save changes</Button>
      </Card>
      <Card>
        <div className="text-lg font-semibold text-white">Active sessions</div>
        <div className="mt-4 text-sm text-slate-400">Session management can be added here with a server-backed session table.</div>
      </Card>
    </div>
  );
}
