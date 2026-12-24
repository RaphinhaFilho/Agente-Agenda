import { createContext, useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { setUnauthorizedHandler } from '@/lib/api';
import { clearToken, getToken, setToken } from '@/lib/auth-storage';
import { authService } from '@/services/authService';
import type { LoginRequest, PerfilUsuario, UsuarioResponse } from '@/types/api';

export interface AuthUser {
  id: number;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
  token: string;
}

interface AuthContextValue {
  usuario: AuthUser | null;
  carregando: boolean;
  login: (payload: LoginRequest) => Promise<void>;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<AuthUser | null>(null);
  const [carregando, setCarregando] = useState(true);
  const navigate = useNavigate();

  const logout = useCallback(() => {
    clearToken();
    setUsuario(null);
    navigate('/login', { replace: true });
  }, [navigate]);

  const hidratar = useCallback(async () => {
    const token = getToken();
    if (!token) {
      setUsuario(null);
      setCarregando(false);
      return;
    }
    try {
      const me = await authService.me();
      setUsuario({
        id: me.id,
        nome: me.nome,
        email: me.email,
        perfil: me.perfil,
        token,
      });
    } catch {
      clearToken();
      setUsuario(null);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    void hidratar();
  }, [hidratar]);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setUsuario(null);
      navigate('/login', { replace: true });
    });
    return () => setUnauthorizedHandler(null);
  }, [navigate]);

  const login = useCallback(async (payload: LoginRequest) => {
    const resposta = await authService.login(payload);
    setToken(resposta.token);
    const me: UsuarioResponse = resposta.usuario ?? (await authService.me());
    setUsuario({
      id: me.id,
      nome: me.nome,
      email: me.email,
      perfil: me.perfil,
      token: resposta.token,
    });
  }, []);

  const value = useMemo(
    () => ({ usuario, carregando, login, logout }),
    [usuario, carregando, login, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
