import { useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { Header } from '@/components/layout/Header';
import { Sidebar } from '@/components/layout/Sidebar';
import { useAuth } from '@/hooks/useAuth';
import { destinoVoltar } from '@/lib/navegacao';

const titulos: Record<string, string> = {
  '/dashboard': 'Dashboard',
  '/usuarios': 'Usuários',
  '/alunos': 'Alunos',
  '/professores': 'Professores',
  '/turmas': 'Turmas',
  '/grupos': 'Grupos',
  '/avaliacoes': 'Avaliações',
  '/meu-grupo': 'Meu grupo',
  '/projeto': 'Projeto',
  '/notas': 'Notas',
  '/meu-perfil': 'Perfil',
  '/acesso-negado': 'Acesso negado',
};

function tituloDaRota(pathname: string) {
  const encontrada = Object.keys(titulos).find((rota) => pathname === rota || pathname.startsWith(`${rota}/`));
  return encontrada ? titulos[encontrada] : 'Desafio UNIFACISA';
}

export function AppLayout() {
  const { usuario, logout } = useAuth();
  const location = useLocation();
  const [menuAberto, setMenuAberto] = useState(false);

  if (!usuario) return null;

  return (
    <div className="flex min-h-screen bg-surface">
      <Sidebar
        perfil={usuario.perfil}
        nome={usuario.nome}
        aberta={menuAberto}
        onClose={() => setMenuAberto(false)}
        onLogout={logout}
      />
      <div className="flex min-w-0 flex-1 flex-col">
        <Header
          titulo={tituloDaRota(location.pathname)}
          nome={usuario.nome}
          perfil={usuario.perfil}
          voltarPara={destinoVoltar(location.pathname)}
          onMenu={() => setMenuAberto(true)}
        />
        <main className="flex-1 p-4 sm:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
