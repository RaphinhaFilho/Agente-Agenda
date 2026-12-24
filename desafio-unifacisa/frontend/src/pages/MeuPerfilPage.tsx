import { Badge } from '@/components/ui/Badge';
import { PageHeader } from '@/components/ui/PageHeader';
import { useAuth } from '@/hooks/useAuth';
import { formatarData, rotuloPerfil } from '@/lib/format';

export function MeuPerfilPage() {
  const { usuario } = useAuth();
  if (!usuario) return null;

  return (
    <>
      <PageHeader title="Meu perfil" description="Dados da conta autenticada. A edição do próprio perfil ainda não está disponível na API." />
      <div className="max-w-xl rounded-xl border border-slate-200 bg-white p-6">
        <dl className="space-y-3 text-sm">
          <div>
            <dt className="text-slate-500">Nome</dt>
            <dd className="font-medium text-navy-900">{usuario.nome}</dd>
          </div>
          <div>
            <dt className="text-slate-500">E-mail</dt>
            <dd className="font-medium text-navy-900">{usuario.email}</dd>
          </div>
          <div>
            <dt className="text-slate-500">Perfil</dt>
            <dd>
              <Badge tone="info">{rotuloPerfil(usuario.perfil)}</Badge>
            </dd>
          </div>
          <div>
            <dt className="text-slate-500">Identificador</dt>
            <dd className="font-medium text-navy-900">{usuario.id}</dd>
          </div>
        </dl>
        <p className="mt-6 text-xs text-slate-400">Sessão iniciada. {formatarData(new Date().toISOString())}</p>
      </div>
    </>
  );
}
