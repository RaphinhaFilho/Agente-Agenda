import { useEffect, useMemo } from 'react';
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
import { useAluno, useAlunos, useAtualizarAluno, useCriarAluno } from '@/hooks/useAlunos';
import { useUsuarios } from '@/hooks/useUsuarios';
import { toApiError } from '@/lib/errors';

const schema = z.object({
  usuarioId: z.string().min(1, 'O usuário é obrigatório.'),
  matricula: z.string().min(1, 'A matrícula é obrigatória.').max(50),
  curso: z.string().min(1, 'O curso é obrigatório.').max(150),
  periodo: z.string().optional(),
  representante: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function AlunoFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const alunoId = id ? Number(id) : undefined;
  const edicao = Boolean(alunoId);
  const detalhe = useAluno(alunoId);
  const alunos = useAlunos();
  const usuarios = useUsuarios({ perfil: 'ALUNO' });
  const criar = useCriarAluno();
  const atualizar = useAtualizarAluno();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { usuarioId: '', matricula: '', curso: '', periodo: '', representante: false },
  });

  const usuariosDisponiveis = useMemo(() => {
    const vinculados = new Set((alunos.data ?? []).map((item) => item.usuarioId));
    if (detalhe.data) vinculados.delete(detalhe.data.usuarioId);
    return (usuarios.data ?? []).filter((usuario) => usuario.ativo && !vinculados.has(usuario.id));
  }, [alunos.data, usuarios.data, detalhe.data]);

  useEffect(() => {
    if (detalhe.data) {
      form.reset({
        usuarioId: String(detalhe.data.usuarioId),
        matricula: detalhe.data.matricula,
        curso: detalhe.data.curso,
        periodo: detalhe.data.periodo ? String(detalhe.data.periodo) : '',
        representante: detalhe.data.representante,
      });
    }
  }, [detalhe.data, form]);

  if ((edicao && detalhe.isLoading) || usuarios.isLoading) return <LoadingState />;

  return (
    <>
      <PageHeader title={edicao ? 'Editar aluno' : 'Novo aluno'} backTo="/alunos" backLabel="Voltar para alunos" />
      <form
        className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
        onSubmit={form.handleSubmit(async (values) => {
          const periodo = values.periodo ? Number(values.periodo) : null;
          try {
            if (edicao && alunoId) {
              await atualizar.mutateAsync({
                id: alunoId,
                payload: {
                  matricula: values.matricula,
                  curso: values.curso,
                  periodo,
                  representante: values.representante,
                },
              });
              toast.success('Aluno atualizado.');
            } else {
              await criar.mutateAsync({
                usuarioId: Number(values.usuarioId),
                matricula: values.matricula,
                curso: values.curso,
                periodo,
                representante: values.representante,
              });
              toast.success('Aluno cadastrado.');
            }
            navigate('/alunos');
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        })}
      >
        <FormField label="Usuário" htmlFor="usuarioId" error={form.formState.errors.usuarioId?.message}>
          <Select id="usuarioId" disabled={edicao} {...form.register('usuarioId')}>
            <option value="">Selecione um usuário ALUNO</option>
            {edicao && detalhe.data ? (
              <option value={String(detalhe.data.usuarioId)}>
                {detalhe.data.nome} ({detalhe.data.email})
              </option>
            ) : null}
            {usuariosDisponiveis.map((usuario) => (
              <option key={usuario.id} value={usuario.id}>
                {usuario.nome} ({usuario.email})
              </option>
            ))}
          </Select>
        </FormField>
        <FormField label="Matrícula" htmlFor="matricula" error={form.formState.errors.matricula?.message}>
          <Input id="matricula" {...form.register('matricula')} />
        </FormField>
        <FormField label="Curso" htmlFor="curso" error={form.formState.errors.curso?.message}>
          <Input id="curso" {...form.register('curso')} />
        </FormField>
        <FormField label="Período" htmlFor="periodo" hint="Opcional, entre 1 e 20." error={form.formState.errors.periodo?.message}>
          <Input id="periodo" type="number" min={1} max={20} {...form.register('periodo')} />
        </FormField>
        <label className="flex items-center gap-2 text-sm text-navy-800">
          <input type="checkbox" {...form.register('representante')} />
          Representante (controlado pelo administrador)
        </label>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar
          </Button>
          <Button variant="secondary" onClick={() => navigate('/alunos')}>
            Cancelar
          </Button>
        </div>
      </form>
    </>
  );
}
