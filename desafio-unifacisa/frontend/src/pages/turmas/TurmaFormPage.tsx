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
import { useProfessores } from '@/hooks/useProfessores';
import { useAtualizarTurma, useCriarTurma, useTurma } from '@/hooks/useTurmas';
import { toApiError } from '@/lib/errors';

const schema = z
  .object({
    nome: z.string().min(1, 'O nome é obrigatório.').max(150),
    codigo: z.string().min(1, 'O código é obrigatório.').max(50),
    curso: z.string().max(150).optional(),
    periodo: z.string().optional(),
    ano: z.string().min(1, 'O ano é obrigatório.'),
    semestre: z.enum(['1', '2']),
    professorResponsavelId: z.string().min(1, 'O professor responsável é obrigatório.'),
    quantidadeMinimaIntegrantes: z.string().min(1, 'A quantidade mínima é obrigatória.'),
    quantidadeMaximaIntegrantes: z.string().min(1, 'A quantidade máxima é obrigatória.'),
    ativa: z.boolean(),
  })
  .superRefine((values, ctx) => {
    const minima = Number(values.quantidadeMinimaIntegrantes);
    const maxima = Number(values.quantidadeMaximaIntegrantes);
    if (!Number.isInteger(minima) || minima < 1) {
      ctx.addIssue({
        code: 'custom',
        path: ['quantidadeMinimaIntegrantes'],
        message: 'A quantidade mínima deve ser um número positivo.',
      });
    }
    if (!Number.isInteger(maxima) || maxima < 1) {
      ctx.addIssue({
        code: 'custom',
        path: ['quantidadeMaximaIntegrantes'],
        message: 'A quantidade máxima deve ser um número positivo.',
      });
    }
    if (Number.isInteger(minima) && Number.isInteger(maxima) && minima > maxima) {
      ctx.addIssue({
        code: 'custom',
        path: ['quantidadeMaximaIntegrantes'],
        message: 'A quantidade mínima deve ser menor ou igual à máxima.',
      });
    }
  });

type FormValues = z.infer<typeof schema>;

export function TurmaFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const turmaId = id ? Number(id) : undefined;
  const edicao = Boolean(turmaId);
  const detalhe = useTurma(turmaId);
  const professores = useProfessores();
  const criar = useCriarTurma();
  const atualizar = useAtualizarTurma();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      nome: '',
      codigo: '',
      curso: '',
      periodo: '',
      ano: String(new Date().getFullYear()),
      semestre: '1',
      professorResponsavelId: '',
      quantidadeMinimaIntegrantes: '2',
      quantidadeMaximaIntegrantes: '5',
      ativa: true,
    },
  });

  useEffect(() => {
    if (detalhe.data) {
      form.reset({
        nome: detalhe.data.nome,
        codigo: detalhe.data.codigo,
        curso: detalhe.data.curso ?? '',
        periodo: detalhe.data.periodo ? String(detalhe.data.periodo) : '',
        ano: String(detalhe.data.ano),
        semestre: String(detalhe.data.semestre) as '1' | '2',
        professorResponsavelId: String(detalhe.data.professorResponsavelId),
        quantidadeMinimaIntegrantes: String(detalhe.data.quantidadeMinimaIntegrantes ?? 2),
        quantidadeMaximaIntegrantes: String(detalhe.data.quantidadeMaximaIntegrantes ?? 5),
        ativa: detalhe.data.ativa,
      });
    }
  }, [detalhe.data, form]);

  if ((edicao && detalhe.isLoading) || professores.isLoading) return <LoadingState />;

  return (
    <>
      <PageHeader title={edicao ? 'Editar turma' : 'Nova turma'} backTo="/turmas" backLabel="Voltar para turmas" />
      <form
        className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
        onSubmit={form.handleSubmit(async (values) => {
          const periodo = values.periodo ? Number(values.periodo) : null;
          const payload = {
            nome: values.nome,
            codigo: values.codigo,
            curso: values.curso || null,
            periodo,
            ano: Number(values.ano),
            semestre: Number(values.semestre),
            professorResponsavelId: Number(values.professorResponsavelId),
            quantidadeMinimaIntegrantes: Number(values.quantidadeMinimaIntegrantes),
            quantidadeMaximaIntegrantes: Number(values.quantidadeMaximaIntegrantes),
            ativa: values.ativa,
          };
          try {
            if (edicao && turmaId) {
              await atualizar.mutateAsync({ id: turmaId, payload });
              toast.success('Turma atualizada.');
            } else {
              await criar.mutateAsync(payload);
              toast.success('Turma cadastrada.');
            }
            navigate('/turmas');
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
        <FormField label="Curso" htmlFor="curso">
          <Input id="curso" {...form.register('curso')} />
        </FormField>
        <FormField label="Período" htmlFor="periodo" hint="Opcional, entre 1 e 20.">
          <Input id="periodo" type="number" min={1} max={20} {...form.register('periodo')} />
        </FormField>
        <FormField label="Ano" htmlFor="ano" error={form.formState.errors.ano?.message}>
          <Input id="ano" type="number" min={2000} max={2100} {...form.register('ano')} />
        </FormField>
        <FormField label="Semestre" htmlFor="semestre">
          <Select id="semestre" {...form.register('semestre')}>
            <option value="1">1</option>
            <option value="2">2</option>
          </Select>
        </FormField>
        <FormField
          label="Professor responsável"
          htmlFor="professorResponsavelId"
          error={form.formState.errors.professorResponsavelId?.message}
        >
          <Select id="professorResponsavelId" {...form.register('professorResponsavelId')}>
            <option value="">Selecione</option>
            {(professores.data ?? [])
              .filter((professor) => professor.ativo)
              .map((professor) => (
                <option key={professor.id} value={professor.id}>
                  {professor.nome} — {professor.matricula}
                </option>
              ))}
          </Select>
        </FormField>
        <FormField
          label="Quantidade mínima de integrantes"
          htmlFor="quantidadeMinimaIntegrantes"
          error={form.formState.errors.quantidadeMinimaIntegrantes?.message}
        >
          <Input id="quantidadeMinimaIntegrantes" type="number" min={1} max={20} {...form.register('quantidadeMinimaIntegrantes')} />
        </FormField>
        <FormField
          label="Quantidade máxima de integrantes"
          htmlFor="quantidadeMaximaIntegrantes"
          error={form.formState.errors.quantidadeMaximaIntegrantes?.message}
        >
          <Input id="quantidadeMaximaIntegrantes" type="number" min={1} max={20} {...form.register('quantidadeMaximaIntegrantes')} />
        </FormField>
        <label className="flex items-center gap-2 text-sm text-navy-800">
          <input type="checkbox" {...form.register('ativa')} />
          Turma ativa
        </label>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar
          </Button>
          <Button variant="secondary" onClick={() => navigate('/turmas')}>
            Cancelar
          </Button>
        </div>
      </form>
    </>
  );
}
