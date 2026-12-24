import { useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import { toast } from 'sonner';
import { Button } from '@/components/ui/Button';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { useAlunos } from '@/hooks/useAlunos';
import { useAlunosDaTurma, useDesvincularAlunoTurma, useVincularAlunoTurma } from '@/hooks/useTurmaAlunos';
import { useTurma } from '@/hooks/useTurmas';
import { toApiError } from '@/lib/errors';
import type { AlunoResponse } from '@/types/api';

export function TurmaAlunosPage() {
  const { id } = useParams();
  const turmaId = Number(id);
  const turma = useTurma(turmaId);
  const vinculados = useAlunosDaTurma(turmaId);
  const todos = useAlunos();
  const vincular = useVincularAlunoTurma(turmaId);
  const desvincular = useDesvincularAlunoTurma(turmaId);
  const [alunoId, setAlunoId] = useState('');
  const [alvo, setAlvo] = useState<AlunoResponse | null>(null);

  const idsVinculados = useMemo(() => new Set((vinculados.data ?? []).map((item) => item.id)), [vinculados.data]);
  const disponiveis = useMemo(
    () => (todos.data ?? []).filter((aluno) => aluno.ativo && !idsVinculados.has(aluno.id)),
    [todos.data, idsVinculados],
  );

  if (turma.isLoading || vinculados.isLoading) return <LoadingState />;
  if (turma.error) return <ErrorState message={toApiError(turma.error).message} />;

  return (
    <>
      <PageHeader
        title={`Alunos da turma ${turma.data?.nome ?? ''}`}
        description="Somente alunos vinculados à turma podem integrar grupos desta oferta."
        backTo="/turmas"
        backLabel="Voltar para turmas"
      />
      <form
        className="mb-6 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 sm:flex-row"
        onSubmit={async (event) => {
          event.preventDefault();
          if (!alunoId) return;
          try {
            await vincular.mutateAsync(Number(alunoId));
            toast.success('Aluno vinculado à turma.');
            setAlunoId('');
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        }}
      >
        <Select value={alunoId} onChange={(event) => setAlunoId(event.target.value)} className="sm:flex-1">
          <option value="">Selecione um aluno ativo</option>
          {disponiveis.map((aluno) => (
            <option key={aluno.id} value={aluno.id}>
              {aluno.nome} — {aluno.matricula}
            </option>
          ))}
        </Select>
        <Button type="submit" loading={vincular.isPending} disabled={!alunoId}>
          Vincular
        </Button>
      </form>
      {vinculados.error ? <ErrorState message={toApiError(vinculados.error).message} /> : null}
      {!vinculados.error && (vinculados.data?.length ?? 0) === 0 ? (
        <EmptyState title="Nenhum aluno vinculado" description="Vincule alunos ativos para habilitar a formação de grupos." />
      ) : null}
      {(vinculados.data?.length ?? 0) > 0 ? (
        <DataTable
          dados={vinculados.data ?? []}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'matricula', titulo: 'Matrícula', render: (item) => item.matricula },
            { chave: 'email', titulo: 'E-mail', render: (item) => item.email, esconderEmMobile: true },
          ]}
          acoes={(item) => (
            <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
              Remover
            </button>
          )}
        />
      ) : null}
      <ConfirmDialog
        open={Boolean(alvo)}
        title="Remover aluno da turma"
        description={`Remover ${alvo?.nome} desta turma?`}
        confirmLabel="Remover"
        loading={desvincular.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await desvincular.mutateAsync(alvo.id);
            toast.success('Aluno removido da turma.');
            setAlvo(null);
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        }}
      />
    </>
  );
}
