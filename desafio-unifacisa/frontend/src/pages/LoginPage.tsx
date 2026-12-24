import { useState } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/ui/Button';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import { useAuth } from '@/hooks/useAuth';
import { toApiError } from '@/lib/errors';
import type { PerfilUsuario } from '@/types/api';

const schema = z.object({
  email: z.string().min(1, 'O e-mail é obrigatório.').email('Informe um e-mail válido.'),
  senha: z.string().min(1, 'A senha é obrigatória.'),
});

type FormValues = z.infer<typeof schema>;

const rotasPorPerfil: Record<PerfilUsuario, string[]> = {
  ADMIN: ['/dashboard', '/meu-perfil', '/usuarios', '/alunos', '/professores', '/turmas', '/grupos'],
  PROFESSOR: ['/dashboard', '/meu-perfil', '/grupos', '/avaliacoes'],
  ALUNO: ['/dashboard', '/meu-perfil', '/meu-grupo', '/projeto', '/notas'],
};

function destinoAposLogin(perfil: PerfilUsuario, from?: string) {
  if (!from || from === '/login' || from === '/acesso-negado') {
    return '/dashboard';
  }
  const permitidas = rotasPorPerfil[perfil] ?? ['/dashboard'];
  return permitidas.some((rota) => from === rota || from.startsWith(`${rota}/`)) ? from : '/dashboard';
}

export function LoginPage() {
  const { usuario, carregando, login } = useAuth();
  const location = useLocation();
  const [erro, setErro] = useState<string | null>(null);
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: '', senha: '' },
  });

  if (!carregando && usuario) {
    const from = (location.state as { from?: string } | null)?.from;
    return <Navigate to={destinoAposLogin(usuario.perfil, from)} replace />;
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-navy-900 px-4">
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-2xl">
        <p className="text-xs uppercase tracking-[0.25em] text-brand-600">UNIFACISA</p>
        <h1 className="mt-2 text-2xl font-semibold text-navy-900">Desafio UNIFACISA</h1>
        <p className="mt-1 mb-6 text-sm text-slate-500">
          Acesso para administradores, professores e representantes de grupo.
        </p>
        <form
          className="space-y-4"
          onSubmit={form.handleSubmit(async (values) => {
            setErro(null);
            try {
              await login(values);
            } catch (error) {
              setErro(toApiError(error).message);
            }
          })}
        >
          <FormField label="E-mail" htmlFor="email" error={form.formState.errors.email?.message}>
            <Input
              id="email"
              type="email"
              autoComplete="email"
              invalid={Boolean(form.formState.errors.email)}
              aria-invalid={Boolean(form.formState.errors.email)}
              {...form.register('email')}
            />
          </FormField>
          <FormField label="Senha" htmlFor="senha" error={form.formState.errors.senha?.message}>
            <Input
              id="senha"
              type="password"
              autoComplete="current-password"
              invalid={Boolean(form.formState.errors.senha)}
              aria-invalid={Boolean(form.formState.errors.senha)}
              {...form.register('senha')}
            />
          </FormField>
          {erro ? (
            <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700" role="alert">
              {erro}
            </p>
          ) : null}
          <Button type="submit" className="w-full" loading={form.formState.isSubmitting}>
            Entrar
          </Button>
        </form>
      </div>
    </div>
  );
}
