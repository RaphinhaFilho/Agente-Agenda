import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import type { PerfilUsuario } from '@/types/api';

interface RoleRouteProps {
  perfis: PerfilUsuario[];
}

export function RoleRoute({ perfis }: RoleRouteProps) {
  const { usuario } = useAuth();
  if (!usuario) {
    return <Navigate to="/login" replace />;
  }
  if (!perfis.includes(usuario.perfil)) {
    return <Navigate to="/acesso-negado" replace />;
  }
  return <Outlet />;
}
