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
import { useAtualizarUsuario, useCriarUsuario, useUsuario } from '@/hooks/useUsuarios';
import { toApiError } from '@/lib/errors';
import type { PerfilUsuario } from '@/types/api';

const schema = z.object({
  nome: z.string().min(1, 'O nome é obrigatório.').max(150),
  email: z.string().min(1, 'O e-mail é obrigatório.').email('Informe um e-mail válido.'),
  senha: z.string().max(72).optional(),
  perfil: z.enum(['ADMIN', 'PROFESSOR', 'ALUNO']),
  ativo: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function UsuarioFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const usuarioId = id ? Number(id) : undefined;
  const edicao = Boolean(usuarioId);
  const detalhe = useUsuario(usuarioId);
  const criar = useCriarUsuario();
  const atualizar = useAtualizarUsuario();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { nome: '', email: '', senha: '', perfil: 'ALUNO', ativo: true },
  });

  useEffect(() => {
    if (detalhe.data) {
      form.reset({
        nome: detalhe.data.nome,
        email: detalhe.data.email,
        senha: '',
        perfil: detalhe.data.perfil,
        ativo: detalhe.data.ativo,
      });
    }
  }, [detalhe.data, form]);

  if (edicao && detalhe.isLoading) return <LoadingState />;

  return (
    <>
      <PageHeader title={edicao ? 'Editar usuário' : 'Novo usuário'} backTo="/usuarios" backLabel="Voltar para usuários" />
      <form
        className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
        onSubmit={form.handleSubmit(async (values) => {
          try {
            if (edicao && usuarioId) {
              await atualizar.mutateAsync({
                id: usuarioId,
                payload: {
                  nome: values.nome,
                  email: values.email,
                  senha: values.senha || undefined,
                  perfil: values.perfil as PerfilUsuario,
                  ativo: values.ativo,
                },
              });
              toast.success('Usuário atualizado.');
            } else {
              if (!values.senha) {
                form.setError('senha', { message: 'A senha é obrigatória.' });
                return;
              }
              await criar.mutateAsync({
                nome: values.nome,
                email: values.email,
                senha: values.senha,
                perfil: values.perfil as PerfilUsuario,
                ativo: values.ativo,
              });
              toast.success('Usuário cadastrado.');
            }
            navigate('/usuarios');
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        })}
      >
        <FormField label="Nome" htmlFor="nome" error={form.formState.errors.nome?.message}>
          <Input id="nome" invalid={Boolean(form.formState.errors.nome)} {...form.register('nome')} />
        </FormField>
        <FormField label="E-mail" htmlFor="email" error={form.formState.errors.email?.message}>
          <Input id="email" type="email" invalid={Boolean(form.formState.errors.email)} {...form.register('email')} />
        </FormField>
        <FormField
          label="Senha"
          htmlFor="senha"
          hint={edicao ? 'Deixe em branco para manter a senha atual.' : undefined}
          error={form.formState.errors.senha?.message}
        >
          <Input id="senha" type="password" invalid={Boolean(form.formState.errors.senha)} {...form.register('senha')} />
        </FormField>
        <FormField label="Perfil" htmlFor="perfil" error={form.formState.errors.perfil?.message}>
          <Select id="perfil" {...form.register('perfil')}>
            <option value="ADMIN">Administrador</option>
            <option value="PROFESSOR">Professor</option>
            <option value="ALUNO">Aluno</option>
          </Select>
        </FormField>
        <label className="flex items-center gap-2 text-sm text-navy-800">
          <input type="checkbox" {...form.register('ativo')} />
          Usuário ativo
        </label>
        <div className="flex gap-2">
          <Button type="submit" loading={form.formState.isSubmitting}>
            Salvar
          </Button>
          <Button variant="secondary" onClick={() => navigate('/usuarios')}>
            Cancelar
          </Button>
        </div>
      </form>
    </>
  );
}
