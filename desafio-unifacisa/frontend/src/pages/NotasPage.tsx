import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { useMeuGrupo } from '@/hooks/useProjeto';
import { toApiError } from '@/lib/errors';

export function NotasPage() {
  const { data, isLoading, error, refetch } = useMeuGrupo();
  if (isLoading) return <LoadingState />;
  if (error) return <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} />;
  if (!data) {
    return (
      <>
        <PageHeader title="Notas" />
        <EmptyState title="Você ainda não está em um grupo" />
      </>
    );
  }

  return (
    <>
      <PageHeader title="Notas" description={`Grupo ${data.nome}`} />
      <article className="mb-6 rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-sm text-slate-500">Nota final</p>
        <p className="text-3xl font-semibold text-navy-900">{data.notaFinal ?? 'Ainda não avaliado'}</p>
      </article>
      {(data.avaliacoes.length === 0) ? <EmptyState title="Nenhuma avaliação lançada" /> : null}
      <div className="space-y-3">
        {data.avaliacoes.map((item) => (
          <article key={item.id} className="rounded-xl border border-slate-200 bg-white p-4">
            <p className="font-medium text-navy-900">
              {item.professorNome}: {item.nota}
            </p>
            <p className="mt-1 text-sm text-slate-600">{item.comentario || 'Sem comentário'}</p>
          </article>
        ))}
      </div>
    </>
  );
}
