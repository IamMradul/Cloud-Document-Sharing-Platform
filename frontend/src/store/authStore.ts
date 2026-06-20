import { create } from 'zustand';
import type { AuthTokens, AuthUser } from '../types';

type AuthState = {
  user: AuthUser | null;
  accessToken: string | null;
  refreshToken: string | null;
  hydrate: () => void;
  setSession: (session: { user: AuthUser } & AuthTokens) => void;
  clearSession: () => void;
};

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  accessToken: null,
  refreshToken: null,
  hydrate: () => {
    const storedUser = localStorage.getItem('clouddocs.user');
    const accessToken = localStorage.getItem('clouddocs.accessToken');
    const refreshToken = localStorage.getItem('clouddocs.refreshToken');
    if (storedUser && accessToken && refreshToken) {
      set({ user: JSON.parse(storedUser) as AuthUser, accessToken, refreshToken });
    }
  },
  setSession: (session) => {
    localStorage.setItem('clouddocs.user', JSON.stringify(session.user));
    localStorage.setItem('clouddocs.accessToken', session.accessToken);
    localStorage.setItem('clouddocs.refreshToken', session.refreshToken);
    set({ user: session.user, accessToken: session.accessToken, refreshToken: session.refreshToken });
  },
  clearSession: () => {
    localStorage.removeItem('clouddocs.user');
    localStorage.removeItem('clouddocs.accessToken');
    localStorage.removeItem('clouddocs.refreshToken');
    set({ user: null, accessToken: null, refreshToken: null });
  }
}));
