'use client';

import { createContext, useContext, useEffect, useState, ReactNode } from 'react';
import { useRouter } from 'next/navigation';
import { api } from '@/lib/api';
import { LoginResponse, Role } from '@/types';

interface AuthUser {
  userId: number;
  fullName: string;
  email: string;
  role: Role;
}

interface AuthContextValue {
  user: AuthUser | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState(true);
  const router = useRouter();

  useEffect(() => {
    const stored = localStorage.getItem('asms_user');
    if (stored) {
      setUser(JSON.parse(stored));
    }
    setLoading(false);
  }, []);

  async function login(email: string, password: string): Promise<AuthUser> {
  const response = await api.post<LoginResponse>('/auth/login', { email, password });
  // response.data is the whole backend response
  const { data, success, message } = response.data;
  
  if (!success) {
    throw new Error(message || 'Login failed');
  }

  const { token, userId, fullName, email: userEmail, role } = data;
  const authUser: AuthUser = { userId, fullName, email: userEmail, role };

  localStorage.setItem('asms_token', token);
  localStorage.setItem('asms_user', JSON.stringify(authUser));
  setUser(authUser);
  return authUser;
}

  function logout() {
    localStorage.removeItem('asms_token');
    localStorage.removeItem('asms_user');
    setUser(null);
    router.push('/login');
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
