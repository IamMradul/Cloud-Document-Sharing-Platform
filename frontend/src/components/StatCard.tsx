import { Card } from './ui';

export function StatCard({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <Card>
      <div className="text-xs uppercase tracking-[0.25em] text-slate-400">{label}</div>
      <div className="mt-3 text-3xl font-semibold text-white">{value}</div>
      {hint && <div className="mt-2 text-sm text-slate-400">{hint}</div>}
    </Card>
  );
}
