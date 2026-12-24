import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Textarea } from '@/components/ui/Textarea';
import { useAvaliacoes, useAtualizarAvaliacao, useCriarAvaliacao } from '@/hooks/useAvaliacoes';
import { useProfessorGrupos, useProfessorMe } from '@/hooks/usePaineis';
import { useProjeto } from '@/hooks/useProjeto';
import { toApiError } from '@/lib/errors';
import type { ProfessorGrupoResponse } from '@/types/api';

const schema = z.object({
  nota: z.string().min(1, 'A nota é obrigatória.'),
  comentario: z.string().max(2000).optional(),
});

type FormValues = z.infer<typeof schema>;

export function AvaliacoesPage() {
  const grupos = useProfessorGrupos();
  const [selecionado, setSelecionado] = useState<ProfessorGrupoResponse | null>(null);

  if (grupos.isLoading) return <LoadingState />;
  if (grupos.error) return <ErrorState message={toApiError(grupos.error).message} />;

  return (
    <>
      <PageHeader title="Avaliações" description="Lance nota somente nos grupos em que você foi atribuído como avaliador." />
      {!grupos.data?.length ? (
        <EmptyState title="Nenhum grupo disponível para avaliação" />
      ) : (
        <DataTable
          dados={grupos.data}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Grupo', render: (item) => item.nome },
            { chave: 'turma', titulo: 'Turma', render: (item) => item.turmaNome },
            {
              chave: 'status',
              titulo: 'Status',
              render: (item) => (item.avaliadoPorMim ? <Badge tone="success">Avaliado</Badge> : <Badge>Pendente</Badge>),
            },
            { chave: 'nota', titulo: 'Nota final', render: (item) => item.notaFinal ?? '—' },
          ]}
          acoes={(item) => (
            <div className="flex gap-2">
              <Link to={`/grupos/${item.id}`} className="text-sm font-medium text-navy-800">
                Projeto
              </Link>
              <button type="button" className="text-sm font-medium text-brand-600" onClick={() => setSelecionado(item)}>
                Avaliar
              </button>
            </div>
          )}
        />
      )}
      {selecionado ? <FormularioAvaliacao grupo={selecionado} onClose={() => setSelecionado(null)} /> : null}
    </>
  );
}

function FormularioAvaliacao({ grupo, onClose }: { grupo: ProfessorGrupoResponse; onClose: () => void }) {
  const avaliacoes = useAvaliacoes(grupo.id);
  const projeto = useProjeto(grupo.id);
  const criar = useCriarAvaliacao(grupo.id);
  const atualizar = useAtualizarAvaliacao();
  const me = useProfessorMe();
  const minha = avaliacoes.data?.find((item) => item.professorId === me.data?.id);
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    values: {
      nota: String(grupo.minhaNota ?? ''),
      comentario: minha?.comentario ?? '',
    },
  });

  return (
    <section className="mt-6 max-w-xl rounded-xl border border-slate-200 bg-white p-6">
      <h2 className="text-lg font-semibold text-navy-900">{grupo.nome}</h2>
      <p className="mb-4 text-sm text-slate-500">
        Projeto: {projeto.data ? projeto.data.titulo : 'ainda não cadastrado'}
      </p>
      <form
        className="space-y-4"
        onSubmit={form.handleSubmit(async (values) => {
          const payload = { nota: Number(values.nota), comentario: values.comentario };
          try {
            if (minha) {
              await atualizar.mutateAsync({ id: minha.id, payload });
              toast.success('Avaliação atualizada.');
            } else {
              await criar.mutateAsync(payload);
              toast.success('Avaliação registrada.');
            }
            onClose();
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        })}
      >
        <FormField label="Nota (0 a 10)" htmlFor="nota" error={form.formState.errors.nota?.message}>
          <Input id="nota" type="number" min={0} max={10} step="0.1" {...form.register('nota')} />
        </FormField>
        <FormField label="Comentário" htmlFor="comentario">
          <Textarea id="comentario" {...form.register('comentario')} />
        </FormField>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar avaliação
          </Button>
          <Button variant="secondary" onClick={onClose}>
            Cancelar
          </Button>
        </div>
      </form>
    </section>
  );
}
