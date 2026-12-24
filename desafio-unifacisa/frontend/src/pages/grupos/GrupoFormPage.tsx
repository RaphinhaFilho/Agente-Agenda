import { useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { toast } from 'sonner';
import { Button } from '@/components/ui/Button';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { useAlunos } from '@/hooks/useAlunos';
import { useAtualizarGrupo, useCriarGrupo, useGrupo } from '@/hooks/useGrupos';
import { useTurmas } from '@/hooks/useTurmas';
import { toApiError } from '@/lib/errors';

const schema = z.object({
  nome: z.string().min(1, 'O nome é obrigatório.').max(150),
  codigo: z.string().min(1, 'O código é obrigatório.').max(50),
  turmaId: z.string().min(1, 'A turma é obrigatória.'),
  representanteId: z.string().min(1, 'O representante é obrigatório.'),
  ativo: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function GrupoFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const grupoId = id ? Number(id) : undefined;
  const edicao = Boolean(grupoId);
  const detalhe = useGrupo(grupoId);
  const turmas = useTurmas({ ativa: true });
  const alunos = useAlunos();
  const criar = useCriarGrupo();
  const atualizar = useAtualizarGrupo();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { nome: '', codigo: '', turmaId: '', representanteId: '', ativo: true },
  });

  useEffect(() => {
    if (detalhe.data) {
      form.reset({
        nome: detalhe.data.nome,
        codigo: detalhe.data.codigo,
        turmaId: String(detalhe.data.turmaId),
        representanteId: String(detalhe.data.representanteId),
        ativo: detalhe.data.ativo,
      });
    }
  }, [detalhe.data, form]);

  if ((edicao && detalhe.isLoading) || turmas.isLoading || alunos.isLoading) return <LoadingState />;

  return (
    <>
      <PageHeader title={edicao ? 'Editar grupo' : 'Novo grupo'} backTo="/grupos" backLabel="Voltar para grupos" />
      <form
        className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
        onSubmit={form.handleSubmit(async (values) => {
          const payload = {
            nome: values.nome,
            codigo: values.codigo,
            turmaId: Number(values.turmaId),
            representanteId: Number(values.representanteId),
            ativo: values.ativo,
          };
          try {
            if (edicao && grupoId) {
              await atualizar.mutateAsync({ id: grupoId, payload });
              toast.success('Grupo atualizado.');
            } else {
              await criar.mutateAsync(payload);
              toast.success('Grupo cadastrado.');
            }
            navigate('/grupos');
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        })}
      >
        <FormField label="Nome" htmlFor="nome" error={form.formState.errors.nome?.message}>
          <Input id="nome" {...form.register('nome')} />
        </FormField>
        <FormField label="Código" htmlFor="codigo" error={form.formState.errors.codigo?.message}>
          <Input id="codigo" {...form.register('codigo')} />
        </FormField>
        <FormField label="Turma" htmlFor="turmaId" error={form.formState.errors.turmaId?.message}>
          <Select id="turmaId" {...form.register('turmaId')}>
            <option value="">Selecione</option>
            {(turmas.data ?? []).map((turma) => (
              <option key={turma.id} value={turma.id}>
                {turma.nome} ({turma.codigo})
              </option>
            ))}
          </Select>
        </FormField>
        <FormField label="Representante" htmlFor="representanteId" error={form.formState.errors.representanteId?.message}>
          <Select id="representanteId" {...form.register('representanteId')}>
            <option value="">Selecione um aluno</option>
            {(alunos.data ?? [])
              .filter((aluno) => aluno.ativo)
              .map((aluno) => (
                <option key={aluno.id} value={aluno.id}>
                  {aluno.nome} — {aluno.matricula}
                </option>
              ))}
          </Select>
        </FormField>
        <label className="flex items-center gap-2 text-sm text-navy-800">
          <input type="checkbox" {...form.register('ativo')} />
          Grupo ativo
        </label>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar
          </Button>
          <Button variant="secondary" onClick={() => navigate('/grupos')}>
            Cancelar
          </Button>
        </div>
      </form>
    </>
  );
}
