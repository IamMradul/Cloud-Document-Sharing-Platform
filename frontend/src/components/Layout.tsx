import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { Archive, FileText, FolderOpen, LayoutDashboard, LogOut, Search, Settings, Share2, Trash2, Upload } from 'lucide-react';
import { useAuthStore } from '../store/authStore';
import { Button } from './ui';
import { SearchBar } from './SearchBar';

const navItems = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/documents', label: 'My Documents', icon: FolderOpen },
  { to: '/shared', label: 'Shared With Me', icon: Share2 },
  { to: '/trash', label: 'Trash', icon: Trash2 },
  { to: '/settings', label: 'Settings', icon: Settings }
];

export function AppLayout() {
  const user = useAuthStore((state) => state.user);
  const clearSession = useAuthStore((state) => state.clearSession);
  const navigate = useNavigate();

  return (
    <div className="min-h-full bg-mesh text-slate-100">
      <div className="mx-auto flex min-h-screen max-w-[1600px]">
        <aside className="hidden w-72 shrink-0 border-r border-white/10 bg-ink-900/55 px-4 py-6 backdrop-blur xl:block">
          <Link to="/" className="mb-8 flex items-center gap-3 px-2 text-lg font-semibold tracking-wide text-white">
            <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-aurora-500/20 text-aurora-400 ring-1 ring-aurora-500/30">
              <FileText size={20} />
            </div>
            CloudDocs
          </Link>
          <nav className="space-y-2">
            {navItems.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-2xl px-3 py-3 text-sm transition ${isActive ? 'bg-white/10 text-white' : 'text-slate-300 hover:bg-white/5 hover:text-white'}`
                }
              >
                <item.icon size={18} />
                {item.label}
              </NavLink>
            ))}
          </nav>
          <div className="mt-8 rounded-3xl border border-white/10 bg-white/5 p-4">
            <p className="text-xs uppercase tracking-[0.24em] text-slate-400">Session</p>
            <div className="mt-3 text-sm text-slate-200">{user?.name ?? 'Guest'}</div>
            <div className="mt-2 text-xs text-slate-400">{user?.email ?? 'Not signed in'}</div>
          </div>
        </aside>

        <main className="flex min-w-0 flex-1 flex-col">
          <header className="sticky top-0 z-20 border-b border-white/10 bg-ink-900/70 px-4 py-4 backdrop-blur md:px-6">
            <div className="flex items-center gap-3">
              <SearchBar />
              <Button className="ml-auto hidden md:inline-flex" onClick={() => navigate('/documents?upload=1')}>
                <Upload size={16} />
                Quick upload
              </Button>
              <Button
                className="bg-white/10 text-white hover:bg-white/15"
                onClick={() => {
                  clearSession();
                  navigate('/login');
                }}
              >
                <LogOut size={16} />
                Logout
              </Button>
            </div>
          </header>
          <div className="flex-1 px-4 py-6 md:px-6">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
