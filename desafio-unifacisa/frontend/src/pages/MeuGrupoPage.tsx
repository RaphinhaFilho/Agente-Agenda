import { useState } from 'react';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { CadastroIntegranteForm } from '@/components/grupo/CadastroIntegranteForm';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { useAdicionarIntegranteMeuGrupo, useRemoverIntegranteMeuGrupo } from '@/hooks/useIntegrantes';
import { useMeuGrupo } from '@/hooks/useProjeto';
import { toApiError } from '@/lib/errors';
import type { IntegranteResponse } from '@/types/api';

export function MeuGrupoPage() {
  const { data, isLoading, error, refetch } = useMeuGrupo();
  const adicionar = useAdicionarIntegranteMeuGrupo();
  const remover = useRemoverIntegranteMeuGrupo();
  const [alvo, setAlvo] = useState<IntegranteResponse | null>(null);

  if (isLoading) return <LoadingState />;
  if (error) return <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} />;
  if (!data) {
    return (
      <>
        <PageHeader title="Meu grupo" />
        <EmptyState
          title="Você ainda não está em um grupo"
          description="Quando o administrador vincular você a um grupo ativo, os dados aparecerão aqui."
        />
      </>
    );
  }

  return (
    <>
      <PageHeader
        title={data.nome}
        description={`${data.codigo} · ${data.turmaNome}`}
        actions={
          data.representanteDoAluno ? <Badge tone="info">Você é o representante</Badge> : <Badge>Integrante</Badge>
        }
      />
      <div className="mb-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Representante</p>
          <p className="font-medium text-navy-900">{data.representanteNome}</p>
        </article>
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Integrantes</p>
          <p className="font-medium text-navy-900">
            {data.quantidadeIntegrantes} / {data.quantidadeMinimaIntegrantes}–{data.quantidadeMaximaIntegrantes}
          </p>
        </article>
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Projeto</p>
          <p className="font-medium text-navy-900">{data.projeto ? data.projeto.titulo : 'Sem projeto'}</p>
        </article>
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Nota final</p>
          <p className="font-medium text-navy-900">{data.notaFinal ?? 'Ainda não avaliado'}</p>
        </article>
      </div>
      {data.representanteDoAluno ? (
        <CadastroIntegranteForm
          loading={adicionar.isPending}
          onSubmit={async (payload) => {
            try {
              await adicionar.mutateAsync(payload);
              toast.success('Aluno cadastrado e adicionado ao grupo.');
            } catch (err) {
              toast.error(toApiError(err).message);
              throw err;
            }
          }}
        />
      ) : (
        <p className="mb-4 text-sm text-slate-500">Somente o representante pode cadastrar e alterar os integrantes.</p>
      )}
      <DataTable
        dados={data.integrantes}
        chave={(item) => item.alunoId}
        colunas={[
          { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
          { chave: 'matricula', titulo: 'Matrícula', render: (item) => item.matricula },
          {
            chave: 'papel',
            titulo: 'Papel',
            render: (item) => (item.representante ? <Badge tone="info">Representante</Badge> : 'Integrante'),
          },
        ]}
        acoes={
          data.representanteDoAluno
            ? (item) =>
                item.representante ? null : (
                  <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
                    Remover
                  </button>
                )
            : undefined
        }
      />
      <ConfirmDialog
        open={Boolean(alvo)}
        title="Remover integrante"
        description={`Remover ${alvo?.nome} do grupo?`}
        confirmLabel="Remover"
        loading={remover.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await remover.mutateAsync(alvo.alunoId);
            toast.success('Integrante removido.');
            setAlvo(null);
          } catch (err) {
            toast.error(toApiError(err).message);
          }
        }}
      />
    </>
  );
}
