import { ShieldAlert } from 'lucide-react';
import { Link } from 'react-router-dom';
import { PageHeader } from '@/components/ui/PageHeader';

export function AcessoNegadoPage() {
  return (
    <>
      <PageHeader title="Acesso negado" backTo="/dashboard" backLabel="Voltar ao dashboard" />
      <div className="rounded-xl border border-amber-200 bg-amber-50 p-8 text-center">
        <ShieldAlert className="mx-auto mb-3 h-10 w-10 text-amber-600" aria-hidden="true" />
        <p className="text-navy-900">Seu perfil não tem permissão para acessar esta página.</p>
        <Link to="/dashboard" className="mt-4 inline-block text-sm font-medium text-brand-600">
          Voltar ao dashboard
        </Link>
      </div>
    </>
  );
}
