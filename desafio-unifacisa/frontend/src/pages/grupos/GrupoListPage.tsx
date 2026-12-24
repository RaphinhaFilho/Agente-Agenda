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
import { useAuth } from '@/hooks/useAuth';
import { useGrupos, useInativarGrupo } from '@/hooks/useGrupos';
import { useProfessorGrupos } from '@/hooks/usePaineis';
import { useTurmas } from '@/hooks/useTurmas';
import { toApiError } from '@/lib/errors';
import type { GrupoResponse } from '@/types/api';

export function GrupoListPage() {
  const { usuario } = useAuth();
  const admin = usuario?.perfil === 'ADMIN';
  const [busca, setBusca] = useState('');
  const [ativo, setAtivo] = useState<'' | 'true' | 'false'>('');
  const [turmaId, setTurmaId] = useState('');
  const [alvo, setAlvo] = useState<GrupoResponse | null>(null);
  const turmas = useTurmas();
  const params = useMemo(
    () => ({
      busca: busca || undefined,
      ativo: ativo === '' ? undefined : ativo === 'true',
      turmaId: turmaId ? Number(turmaId) : undefined,
    }),
    [busca, ativo, turmaId],
  );
  const { data, isLoading, error, refetch } = useGrupos(params, admin);
  const inativar = useInativarGrupo();

  if (!admin) {
    return <GruposProfessorPage />;
  }

  return (
    <>
      <PageHeader
        title="Grupos"
        description="Grupos vinculados a uma turma, com aluno representante."
        actions={
          <Link to="/grupos/novo">
            <Button>Novo grupo</Button>
          </Link>
        }
      />
      <div className="mb-4 grid gap-3 md:grid-cols-3">
        <Input placeholder="Buscar por nome ou código" value={busca} onChange={(e) => setBusca(e.target.value)} />
        <Select value={turmaId} onChange={(e) => setTurmaId(e.target.value)}>
          <option value="">Todas as turmas</option>
          {(turmas.data ?? []).map((turma) => (
            <option key={turma.id} value={turma.id}>
              {turma.nome}
            </option>
          ))}
        </Select>
        <Select value={ativo} onChange={(e) => setAtivo(e.target.value as '' | 'true' | 'false')}>
          <option value="">Todos</option>
          <option value="true">Ativos</option>
          <option value="false">Inativos</option>
        </Select>
      </div>
      {isLoading ? <LoadingState /> : null}
      {error ? <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} /> : null}
      {!isLoading && !error && data?.length === 0 ? <EmptyState title="Nenhum grupo encontrado" /> : null}
      {data && data.length > 0 ? (
        <DataTable
          dados={data}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'codigo', titulo: 'Código', render: (item) => item.codigo },
            { chave: 'turma', titulo: 'Turma', render: (item) => item.turmaNome, esconderEmMobile: true },
            { chave: 'representante', titulo: 'Representante', render: (item) => item.representanteNome },
            {
              chave: 'ativo',
              titulo: 'Status',
              render: (item) => <Badge tone={item.ativo ? 'success' : 'danger'}>{item.ativo ? 'Ativo' : 'Inativo'}</Badge>,
            },
          ]}
          acoes={(item) => (
            <div className="flex gap-2">
              <Link to={`/grupos/${item.id}`} className="text-sm font-medium text-navy-800">
                Detalhes
              </Link>
              <Link to={`/grupos/${item.id}/editar`} className="text-sm font-medium text-brand-600">
                Editar
              </Link>
              {item.ativo ? (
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
        title="Desativar grupo"
        description="O grupo será inativado. Turma e aluno representante serão preservados."
        confirmLabel="Desativar"
        loading={inativar.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await inativar.mutateAsync(alvo.id);
            toast.success('Grupo inativado.');
            setAlvo(null);
          } catch (err) {
            toast.error(toApiError(err).message);
          }
        }}
      />
    </>
  );
}

function GruposProfessorPage() {
  const { data, isLoading, error, refetch } = useProfessorGrupos();
  if (isLoading) return <LoadingState />;
  if (error) return <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} />;
  return (
    <>
      <PageHeader title="Grupos" description="Grupos nos quais você foi atribuído como avaliador." />
      {!data?.length ? (
        <EmptyState title="Nenhum grupo atribuído" description="O administrador ainda não definiu você como avaliador." />
      ) : (
        <DataTable
          dados={data}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'turma', titulo: 'Turma', render: (item) => item.turmaNome },
            {
              chave: 'status',
              titulo: 'Avaliação',
              render: (item) => (item.avaliadoPorMim ? <Badge tone="success">Avaliado</Badge> : <Badge>Pendente</Badge>),
            },
            {
              chave: 'nota',
              titulo: 'Nota final',
              render: (item) => item.notaFinal ?? 'Ainda não avaliado',
            },
          ]}
          acoes={(item) => (
            <Link to={`/grupos/${item.id}`} className="text-sm font-medium text-brand-600">
              Abrir
            </Link>
          )}
        />
      )}
    </>
  );
}
