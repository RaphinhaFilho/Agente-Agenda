import { NavLink } from 'react-router-dom';
import {
  BookOpen,
  ClipboardCheck,
  FileText,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  Users,
  UserRound,
  UsersRound,
  FolderKanban,
  Star,
} from 'lucide-react';
import { rotuloPerfil } from '@/lib/format';
import { cn } from '@/lib/cn';
import type { PerfilUsuario } from '@/types/api';

interface SidebarProps {
  perfil: PerfilUsuario;
  nome: string;
  aberta: boolean;
  onClose: () => void;
  onLogout: () => void;
}

const itens = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, perfis: ['ADMIN', 'PROFESSOR', 'ALUNO'] },
  { to: '/usuarios', label: 'Usuários', icon: Users, perfis: ['ADMIN'] },
  { to: '/alunos', label: 'Alunos', icon: GraduationCap, perfis: ['ADMIN'] },
  { to: '/professores', label: 'Professores', icon: UserRound, perfis: ['ADMIN'] },
  { to: '/turmas', label: 'Turmas', icon: BookOpen, perfis: ['ADMIN'] },
  { to: '/grupos', label: 'Grupos', icon: UsersRound, perfis: ['ADMIN', 'PROFESSOR'] },
  { to: '/avaliacoes', label: 'Avaliações', icon: ClipboardCheck, perfis: ['PROFESSOR'] },
  { to: '/meu-grupo', label: 'Meu grupo', icon: FolderKanban, perfis: ['ALUNO'] },
  { to: '/projeto', label: 'Projeto', icon: FileText, perfis: ['ALUNO'] },
  { to: '/notas', label: 'Notas', icon: Star, perfis: ['ALUNO'] },
  { to: '/meu-perfil', label: 'Perfil', icon: UserRound, perfis: ['ADMIN', 'PROFESSOR', 'ALUNO'] },
] as const;

export function Sidebar({ perfil, nome, aberta, onClose, onLogout }: SidebarProps) {
  return (
    <>
      {aberta ? (
        <button
          type="button"
          className="fixed inset-0 z-30 bg-navy-950/40 lg:hidden"
          aria-label="Fechar menu"
          onClick={onClose}
        />
      ) : null}
      <aside
        className={cn(
          'fixed inset-y-0 left-0 z-40 flex w-72 flex-col bg-navy-900 text-white transition-transform lg:static lg:translate-x-0',
          aberta ? 'translate-x-0' : '-translate-x-full',
        )}
      >
        <div className="border-b border-white/10 px-6 py-5">
          <p className="text-xs uppercase tracking-[0.2em] text-brand-400">UNIFACISA</p>
          <h1 className="mt-1 text-lg font-semibold">Desafio UNIFACISA</h1>
        </div>
        <nav className="flex-1 space-y-1 overflow-y-auto p-4">
          {itens
            .filter((item) => (item.perfis as readonly PerfilUsuario[]).includes(perfil))
            .map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={({ isActive }) =>
                  cn(
                    'flex items-center gap-3 rounded-lg px-3 py-2 text-sm transition',
                    isActive ? 'bg-brand-600 text-white' : 'text-slate-200 hover:bg-white/10',
                  )
                }
              >
                <item.icon className="h-4 w-4" aria-hidden="true" />
                {item.label}
              </NavLink>
            ))}
        </nav>
        <div className="border-t border-white/10 p-4">
          <p className="truncate text-sm font-medium">{nome}</p>
          <p className="mb-3 text-xs text-slate-300">{rotuloPerfil(perfil)}</p>
          <button
            type="button"
            onClick={onLogout}
            className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left text-sm text-slate-200 hover:bg-white/10"
          >
            <LogOut className="h-4 w-4" aria-hidden="true" />
            Sair
          </button>
        </div>
      </aside>
    </>
  );
}
