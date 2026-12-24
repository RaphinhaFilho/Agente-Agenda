import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { useInativarTurma, useTurmas } from '@/hooks/useTurmas';
import { toApiError } from '@/lib/errors';
import type { TurmaResponse } from '@/types/api';

export function TurmaListPage() {
  const [busca, setBusca] = useState('');
  const [ativa, setAtiva] = useState<'' | 'true' | 'false'>('');
  const [alvo, setAlvo] = useState<TurmaResponse | null>(null);
  const params = useMemo(
    () => ({ busca: busca || undefined, ativa: ativa === '' ? undefined : ativa === 'true' }),
    [busca, ativa],
  );
  const { data, isLoading, error, refetch } = useTurmas(params);
  const inativar = useInativarTurma();

  return (
    <>
      <PageHeader
        title="Turmas"
        description="Ofertas acadêmicas com professor responsável."
        actions={
          <Link to="/turmas/nova">
            <Button>Nova turma</Button>
          </Link>
        }
      />
      <div className="mb-4 grid gap-3 md:grid-cols-2">
        <Input placeholder="Buscar por nome ou código" value={busca} onChange={(e) => setBusca(e.target.value)} />
        <Select value={ativa} onChange={(e) => setAtiva(e.target.value as '' | 'true' | 'false')}>
          <option value="">Todas</option>
          <option value="true">Ativas</option>
          <option value="false">Inativas</option>
        </Select>
      </div>
      {isLoading ? <LoadingState /> : null}
      {error ? <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} /> : null}
      {!isLoading && !error && data?.length === 0 ? <EmptyState title="Nenhuma turma encontrada" /> : null}
      {data && data.length > 0 ? (
        <DataTable
          dados={data}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'codigo', titulo: 'Código', render: (item) => item.codigo },
            { chave: 'professor', titulo: 'Professor', render: (item) => item.professorNome, esconderEmMobile: true },
            { chave: 'ano', titulo: 'Ano/Sem.', render: (item) => `${item.ano}/${item.semestre}` },
            {
              chave: 'ativa',
              titulo: 'Status',
              render: (item) => <Badge tone={item.ativa ? 'success' : 'danger'}>{item.ativa ? 'Ativa' : 'Inativa'}</Badge>,
            },
          ]}
          acoes={(item) => (
            <div className="flex gap-2">
              <Link to={`/turmas/${item.id}/alunos`} className="text-sm font-medium text-navy-800">
                Alunos
              </Link>
              <Link to={`/turmas/${item.id}/editar`} className="text-sm font-medium text-brand-600">
                Editar
              </Link>
              {item.ativa ? (
                <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
                  Desativar
                </button>
              ) : null}
            </div>
          )}
        />
      ) : null}
      <ConfirmDialog
        open={Boolean(alvo)}
        title="Desativar turma"
        description="A turma será inativada e permanecerá no histórico. O professor não será apagado."
        confirmLabel="Desativar"
        loading={inativar.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await inativar.mutateAsync(alvo.id);
            toast.success('Turma inativada.');
            setAlvo(null);
          } catch (err) {
            toast.error(toApiError(err).message);
          }
        }}
      />
    </>
  );
}
