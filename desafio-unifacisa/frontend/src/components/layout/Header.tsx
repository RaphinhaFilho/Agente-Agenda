import { Link } from 'react-router-dom';
import { ArrowLeft, Menu } from 'lucide-react';
import { rotuloPerfil } from '@/lib/format';
import type { PerfilUsuario } from '@/types/api';

interface HeaderProps {
  titulo: string;
  nome: string;
  perfil: PerfilUsuario;
  voltarPara?: string | null;
  onMenu: () => void;
}

export function Header({ titulo, nome, perfil, voltarPara, onMenu }: HeaderProps) {
  return (
    <header className="sticky top-0 z-20 flex items-center justify-between border-b border-slate-200 bg-white/95 px-4 py-3 backdrop-blur">
      <div className="flex items-center gap-3">
        <button
          type="button"
          className="rounded-lg p-2 text-navy-800 hover:bg-slate-100 lg:hidden"
          onClick={onMenu}
          aria-label="Abrir menu"
        >
          <Menu className="h-5 w-5" />
        </button>
        <div>
          {voltarPara ? (
            <Link
              to={voltarPara}
              className="mb-0.5 inline-flex items-center gap-1 text-xs font-medium text-brand-600 hover:text-brand-500"
            >
              <ArrowLeft className="h-3.5 w-3.5" aria-hidden="true" />
              Voltar
            </Link>
          ) : (
            <p className="text-xs uppercase tracking-wide text-slate-500">Painel</p>
          )}
          <h2 className="text-base font-semibold text-navy-900">{titulo}</h2>
        </div>
      </div>
      <div className="hidden text-right sm:block">
        <p className="text-sm font-medium text-navy-900">{nome}</p>
        <p className="text-xs text-slate-500">{rotuloPerfil(perfil)}</p>
      </div>
    </header>
  );
}
