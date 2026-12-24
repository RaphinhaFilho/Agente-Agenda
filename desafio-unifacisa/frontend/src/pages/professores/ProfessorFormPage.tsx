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
import { useAtualizarProfessor, useCriarProfessor, useProfessor, useProfessores } from '@/hooks/useProfessores';
import { useUsuarios } from '@/hooks/useUsuarios';
import { toApiError } from '@/lib/errors';

const schema = z.object({
  usuarioId: z.string().min(1, 'O usuário é obrigatório.'),
  matricula: z.string().min(1, 'A matrícula é obrigatória.').max(50),
  curso: z.string().max(150).optional(),
});

type FormValues = z.infer<typeof schema>;

export function ProfessorFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const professorId = id ? Number(id) : undefined;
  const edicao = Boolean(professorId);
  const detalhe = useProfessor(professorId);
  const professores = useProfessores();
  const usuarios = useUsuarios({ perfil: 'PROFESSOR' });
  const criar = useCriarProfessor();
  const atualizar = useAtualizarProfessor();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { usuarioId: '', matricula: '', curso: '' },
  });

  const usuariosDisponiveis = useMemo(() => {
    const vinculados = new Set((professores.data ?? []).map((item) => item.usuarioId));
    if (detalhe.data) vinculados.delete(detalhe.data.usuarioId);
    return (usuarios.data ?? []).filter((usuario) => usuario.ativo && !vinculados.has(usuario.id));
  }, [professores.data, usuarios.data, detalhe.data]);

  useEffect(() => {
    if (detalhe.data) {
      form.reset({
        usuarioId: String(detalhe.data.usuarioId),
        matricula: detalhe.data.matricula,
        curso: detalhe.data.curso ?? '',
      });
    }
  }, [detalhe.data, form]);

  if ((edicao && detalhe.isLoading) || usuarios.isLoading) return <LoadingState />;

  return (
    <>
      <PageHeader
        title={edicao ? 'Editar professor' : 'Novo professor'}
        backTo="/professores"
        backLabel="Voltar para professores"
      />
      <form
        className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
        onSubmit={form.handleSubmit(async (values) => {
          try {
            if (edicao && professorId) {
              await atualizar.mutateAsync({
                id: professorId,
                payload: { matricula: values.matricula, curso: values.curso || null },
              });
              toast.success('Professor atualizado.');
            } else {
              await criar.mutateAsync({
                usuarioId: Number(values.usuarioId),
                matricula: values.matricula,
                curso: values.curso || null,
              });
              toast.success('Professor cadastrado.');
            }
            navigate('/professores');
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        })}
      >
        <FormField label="Usuário" htmlFor="usuarioId" error={form.formState.errors.usuarioId?.message}>
          <Select id="usuarioId" disabled={edicao} {...form.register('usuarioId')}>
            <option value="">Selecione um usuário PROFESSOR</option>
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
        <FormField label="Matrícula funcional" htmlFor="matricula" error={form.formState.errors.matricula?.message}>
          <Input id="matricula" {...form.register('matricula')} />
        </FormField>
        <FormField label="Curso" htmlFor="curso" hint="Opcional.">
          <Input id="curso" {...form.register('curso')} />
        </FormField>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar
          </Button>
          <Button variant="secondary" onClick={() => navigate('/professores')}>
            Cancelar
          </Button>
        </div>
      </form>
    </>
  );
}
