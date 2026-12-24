import { Link } from 'react-router-dom';
import { BookOpen, ClipboardCheck, GraduationCap, UserRound, Users, UsersRound } from 'lucide-react';
import { Badge } from '@/components/ui/Badge';
import { ErrorState } from '@/components/ui/ErrorState';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { useAuth } from '@/hooks/useAuth';
import { useAlunos } from '@/hooks/useAlunos';
import { useGrupos } from '@/hooks/useGrupos';
import { useAlunoMe, useProfessorGrupos, useProfessorMe, useProfessorTurmas } from '@/hooks/usePaineis';
import { useMeuGrupo } from '@/hooks/useProjeto';
import { useProfessores } from '@/hooks/useProfessores';
import { useTurmas } from '@/hooks/useTurmas';
import { useUsuarios } from '@/hooks/useUsuarios';
import { toApiError } from '@/lib/errors';

function CardResumo({ titulo, valor, icon: Icon }: { titulo: string; valor: string; icon: typeof Users }) {
  return (
    <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-lg bg-brand-600/10 text-brand-600">
        <Icon className="h-5 w-5" aria-hidden="true" />
      </div>
      <p className="text-sm text-slate-500">{titulo}</p>
      <p className="mt-1 text-2xl font-semibold text-navy-900">{valor}</p>
    </article>
  );
}

function DashboardAdmin() {
  const usuarios = useUsuarios();
  const alunos = useAlunos();
  const professores = useProfessores();
  const turmas = useTurmas();
  const grupos = useGrupos();
  const carregando = [usuarios, alunos, professores, turmas, grupos].some((q) => q.isLoading);
  const erro = [usuarios, alunos, professores, turmas, grupos].find((q) => q.error)?.error;

  if (carregando) return <LoadingState />;
  if (erro) return <ErrorState message={toApiError(erro).message} onRetry={() => void usuarios.refetch()} />;

  const listaGrupos = grupos.data ?? [];
  const comProjeto = listaGrupos.filter((item) => item.temProjeto).length;
  const avaliados = listaGrupos.filter((item) => item.notaFinal != null).length;

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <CardResumo titulo="Usuários" valor={String(usuarios.data?.length ?? 0)} icon={Users} />
      <CardResumo titulo="Alunos" valor={String(alunos.data?.length ?? 0)} icon={GraduationCap} />
      <CardResumo titulo="Professores" valor={String(professores.data?.length ?? 0)} icon={UserRound} />
      <CardResumo titulo="Turmas" valor={String(turmas.data?.length ?? 0)} icon={BookOpen} />
      <CardResumo titulo="Grupos" valor={String(listaGrupos.length)} icon={UsersRound} />
      <CardResumo titulo="Grupos com projeto" valor={String(comProjeto)} icon={ClipboardCheck} />
      <CardResumo titulo="Grupos sem projeto" valor={String(listaGrupos.length - comProjeto)} icon={ClipboardCheck} />
      <CardResumo titulo="Grupos avaliados" valor={String(avaliados)} icon={ClipboardCheck} />
    </div>
  );
}

function DashboardProfessor() {
  const me = useProfessorMe();
  const turmas = useProfessorTurmas();
  const grupos = useProfessorGrupos();
  if (me.isLoading || turmas.isLoading || grupos.isLoading) return <LoadingState />;
  if (me.error) return <ErrorState message={toApiError(me.error).message} />;

  const pendentes = (grupos.data ?? []).filter((item) => !item.avaliadoPorMim).length;
  const realizados = (grupos.data ?? []).filter((item) => item.avaliadoPorMim).length;

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <article className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="text-lg font-semibold text-navy-900">Olá, {me.data?.nome}</h2>
        <p className="mt-2 text-sm text-slate-600">Matrícula {me.data?.matricula}</p>
        <p className="mt-3 text-sm text-slate-600">
          Turmas responsáveis: {(turmas.data ?? []).map((item) => item.nome).join(', ') || 'nenhuma turma vinculada'}
        </p>
        <p className="mt-3 text-sm text-slate-600">
          Avaliações realizadas: {realizados} · pendentes: {pendentes}
        </p>
      </article>
      <article className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="text-lg font-semibold text-navy-900">Atalhos</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          <Link className="rounded-lg bg-brand-600 px-4 py-2 text-sm text-white" to="/grupos">
            Ver grupos
          </Link>
          <Link className="rounded-lg border border-slate-300 px-4 py-2 text-sm text-navy-800" to="/avaliacoes">
            Avaliações
          </Link>
        </div>
      </article>
    </div>
  );
}

function DashboardAluno({ nome }: { nome: string }) {
  const aluno = useAlunoMe();
  const grupo = useMeuGrupo();
  if (aluno.isLoading || grupo.isLoading) return <LoadingState />;

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <article className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="text-lg font-semibold text-navy-900">Olá, {nome}</h2>
        <p className="mt-2 text-sm text-slate-600">
          {aluno.data ? `Matrícula ${aluno.data.matricula}` : 'Cadastro acadêmico ainda não encontrado.'}
        </p>
        {grupo.data ? (
          <div className="mt-3 space-y-1 text-sm text-slate-600">
            <p className="mb-2">
              {grupo.data.representanteDoAluno ? (
                <Badge tone="info">Você é o representante</Badge>
              ) : (
                <Badge>Integrante</Badge>
              )}
            </p>
            <p>Grupo: {grupo.data.nome}</p>
            <p>Turma: {grupo.data.turmaNome}</p>
            <p>Projeto: {grupo.data.projeto ? grupo.data.projeto.titulo : 'ainda sem projeto'}</p>
            <p>Nota final: {grupo.data.notaFinal ?? 'Ainda não avaliado'}</p>
          </div>
        ) : (
          <p className="mt-3 text-sm text-slate-600">Você ainda não está vinculado a um grupo.</p>
        )}
      </article>
      <article className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="text-lg font-semibold text-navy-900">Atalhos</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          <Link className="rounded-lg bg-brand-600 px-4 py-2 text-sm text-white" to="/meu-grupo">
            Meu grupo
          </Link>
          <Link className="rounded-lg border border-slate-300 px-4 py-2 text-sm text-navy-800" to="/projeto">
            Projeto
          </Link>
          <Link className="rounded-lg border border-slate-300 px-4 py-2 text-sm text-navy-800" to="/notas">
            Notas
          </Link>
        </div>
      </article>
    </div>
  );
}

export function DashboardPage() {
  const { usuario } = useAuth();
  if (!usuario) return null;

  return (
    <>
      <PageHeader title="Dashboard" description="Visão geral da plataforma acadêmica." />
      {usuario.perfil === 'ADMIN' ? <DashboardAdmin /> : null}
      {usuario.perfil === 'PROFESSOR' ? <DashboardProfessor /> : null}
      {usuario.perfil === 'ALUNO' ? <DashboardAluno nome={usuario.nome} /> : null}
    </>
  );
}
