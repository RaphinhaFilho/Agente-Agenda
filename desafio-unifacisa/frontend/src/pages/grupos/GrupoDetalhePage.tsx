import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { CadastroIntegranteForm } from '@/components/grupo/CadastroIntegranteForm';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { Textarea } from '@/components/ui/Textarea';
import { useAuth } from '@/hooks/useAuth';
import {
  useAtribuirAvaliador,
  useAvaliacoes,
  useAvaliadores,
  useRemoverAvaliador,
} from '@/hooks/useAvaliacoes';
import { useAdicionarIntegrante, useIntegrantes, useRemoverIntegrante } from '@/hooks/useIntegrantes';
import { useGrupo } from '@/hooks/useGrupos';
import { useProfessores } from '@/hooks/useProfessores';
import { useEnviarPdf, useProjeto, useSalvarProjeto } from '@/hooks/useProjeto';
import { toApiError } from '@/lib/errors';
import { projetoService } from '@/services/projetoService';
import type { IntegranteResponse } from '@/types/api';

export function GrupoDetalhePage() {
  const { id } = useParams();
  const grupoId = Number(id);
  const { usuario } = useAuth();
  const admin = usuario?.perfil === 'ADMIN';
  const grupo = useGrupo(grupoId);
  const integrantes = useIntegrantes(grupoId);
  const projeto = useProjeto(grupoId);
  const avaliacoes = useAvaliacoes(grupoId);
  const avaliadores = useAvaliadores(grupoId, admin);
  const professores = useProfessores();
  const adicionar = useAdicionarIntegrante(grupoId);
  const remover = useRemoverIntegrante(grupoId);
  const atribuir = useAtribuirAvaliador(grupoId);
  const removerAvaliador = useRemoverAvaliador(grupoId);
  const salvarProjeto = useSalvarProjeto(grupoId, Boolean(projeto.data));
  const enviarPdf = useEnviarPdf(grupoId);
  const [professorId, setProfessorId] = useState('');
  const [alvo, setAlvo] = useState<IntegranteResponse | null>(null);
  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [link, setLink] = useState('');

  if (grupo.isLoading) return <LoadingState />;
  if (grupo.error) return <ErrorState message={toApiError(grupo.error).message} />;
  if (!grupo.data) return <EmptyState title="Grupo não encontrado" />;

  const dados = grupo.data;

  return (
    <>
      <PageHeader
        title={dados.nome}
        description={`${dados.codigo} · ${dados.turmaNome}`}
        backTo="/grupos"
        backLabel="Voltar para grupos"
        actions={
          admin ? (
            <Link to={`/grupos/${dados.id}/editar`}>
              <Button variant="secondary">Editar</Button>
            </Link>
          ) : null
        }
      />
      <div className="mb-6 grid gap-4 sm:grid-cols-3">
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Representante</p>
          <p className="font-medium text-navy-900">{dados.representanteNome}</p>
        </article>
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Integrantes</p>
          <p className="font-medium text-navy-900">{dados.quantidadeIntegrantes ?? integrantes.data?.length ?? '—'}</p>
        </article>
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-sm text-slate-500">Nota final</p>
          <p className="font-medium text-navy-900">{dados.notaFinal ?? 'Ainda não avaliado'}</p>
        </article>
      </div>

      <section className="mb-6 rounded-xl border border-slate-200 bg-white p-5">
        <h2 className="mb-3 text-lg font-semibold text-navy-900">Integrantes</h2>
        {admin ? (
          <CadastroIntegranteForm
            loading={adicionar.isPending}
            onSubmit={async (payload) => {
              try {
                await adicionar.mutateAsync(payload);
                toast.success('Aluno cadastrado e adicionado ao grupo.');
              } catch (error) {
                toast.error(toApiError(error).message);
                throw error;
              }
            }}
          />
        ) : null}
        {integrantes.isLoading ? <LoadingState /> : null}
        {(integrantes.data?.length ?? 0) === 0 ? <EmptyState title="Nenhum integrante" /> : null}
        {(integrantes.data?.length ?? 0) > 0 ? (
          <DataTable
            dados={integrantes.data ?? []}
            chave={(item) => item.alunoId}
            colunas={[
              { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
              { chave: 'matricula', titulo: 'Matrícula', render: (item) => item.matricula },
              {
                chave: 'papel',
                titulo: 'Papel',
                render: (item) => (item.representante ? <Badge tone="info">Representante</Badge> : 'Integrante'),
              },
            ]}
            acoes={
              admin
                ? (item) =>
                    item.representante ? null : (
                      <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
                        Remover
                      </button>
                    )
                : undefined
            }
          />
        ) : null}
      </section>

      <section className="mb-6 rounded-xl border border-slate-200 bg-white p-5">
        <h2 className="mb-3 text-lg font-semibold text-navy-900">Projeto</h2>
        {projeto.isError && toApiError(projeto.error).status === 404 ? (
          <EmptyState title="Grupo ainda sem projeto" />
        ) : null}
        {projeto.data ? (
          <div className="space-y-2 text-sm">
            <p>
              <strong>Título:</strong> {projeto.data.titulo}
            </p>
            <p>
              <strong>Descrição:</strong> {projeto.data.descricao || '—'}
            </p>
            <p>
              <strong>Arquivo:</strong> {projeto.data.possuiArquivo ? projeto.data.nomeArquivo : 'Nenhum PDF enviado'}
            </p>
            {projeto.data.possuiArquivo ? (
              <Button
                variant="secondary"
                onClick={async () => {
                  const blob = await projetoService.baixarArquivo(grupoId);
                  const url = URL.createObjectURL(blob);
                  const linkDownload = document.createElement('a');
                  linkDownload.href = url;
                  linkDownload.download = projeto.data?.nomeArquivo || 'projeto.pdf';
                  linkDownload.click();
                  URL.revokeObjectURL(url);
                }}
              >
                Baixar PDF
              </Button>
            ) : null}
          </div>
        ) : null}
        {admin ? (
          <form
            className="mt-4 space-y-3"
            onSubmit={async (event) => {
              event.preventDefault();
              try {
                await salvarProjeto.mutateAsync({ titulo, descricao, link });
                toast.success('Projeto salvo.');
              } catch (error) {
                toast.error(toApiError(error).message);
              }
            }}
          >
            <FormField label="Título" htmlFor="titulo-projeto">
              <Input id="titulo-projeto" value={titulo} onChange={(event) => setTitulo(event.target.value)} />
            </FormField>
            <FormField label="Descrição" htmlFor="descricao-projeto">
              <Textarea id="descricao-projeto" value={descricao} onChange={(event) => setDescricao(event.target.value)} />
            </FormField>
            <FormField label="Link" htmlFor="link-projeto">
              <Input id="link-projeto" value={link} onChange={(event) => setLink(event.target.value)} />
            </FormField>
            <Button type="submit" loading={salvarProjeto.isPending}>
              {projeto.data ? 'Atualizar projeto' : 'Cadastrar projeto'}
            </Button>
            <Input
              type="file"
              accept="application/pdf"
              onChange={async (event) => {
                const arquivo = event.target.files?.[0];
                if (!arquivo) return;
                try {
                  await enviarPdf.mutateAsync(arquivo);
                  toast.success('PDF enviado.');
                } catch (error) {
                  toast.error(toApiError(error).message);
                }
              }}
            />
          </form>
        ) : null}
      </section>

      {admin ? (
        <section className="mb-6 rounded-xl border border-slate-200 bg-white p-5">
          <h2 className="mb-3 text-lg font-semibold text-navy-900">Avaliadores</h2>
          <form
            className="mb-4 flex flex-col gap-2 sm:flex-row"
            onSubmit={async (event) => {
              event.preventDefault();
              if (!professorId) return;
              try {
                await atribuir.mutateAsync(Number(professorId));
                toast.success('Avaliador atribuído.');
                setProfessorId('');
              } catch (error) {
                toast.error(toApiError(error).message);
              }
            }}
          >
            <Select value={professorId} onChange={(event) => setProfessorId(event.target.value)} className="sm:flex-1">
              <option value="">Selecione um professor</option>
              {(professores.data ?? [])
                .filter((item) => item.ativo)
                .map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.nome}
                  </option>
                ))}
            </Select>
            <Button type="submit" loading={atribuir.isPending}>
              Atribuir
            </Button>
          </form>
          {(avaliadores.data ?? []).map((item) => (
            <div key={item.professorId} className="flex items-center justify-between border-t border-slate-100 py-2 text-sm">
              <span>
                {item.nome} ({item.matricula})
              </span>
              <button
                type="button"
                className="text-red-600"
                onClick={async () => {
                  try {
                    await removerAvaliador.mutateAsync(item.professorId);
                    toast.success('Avaliador removido.');
                  } catch (error) {
                    toast.error(toApiError(error).message);
                  }
                }}
              >
                Remover
              </button>
            </div>
          ))}
        </section>
      ) : null}

      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <h2 className="mb-3 text-lg font-semibold text-navy-900">Avaliações</h2>
        {(avaliacoes.data?.length ?? 0) === 0 ? <EmptyState title="Ainda não avaliado" /> : null}
        {(avaliacoes.data ?? []).map((item) => (
          <article key={item.id} className="border-t border-slate-100 py-3 text-sm">
            <p className="font-medium text-navy-900">
              {item.professorNome}: {item.nota}
            </p>
            <p className="text-slate-600">{item.comentario || 'Sem comentário'}</p>
          </article>
        ))}
      </section>

      <ConfirmDialog
        open={Boolean(alvo)}
        title="Remover integrante"
        description={`Remover ${alvo?.nome} do grupo?`}
        confirmLabel="Remover"
        loading={remover.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await remover.mutateAsync(alvo.alunoId);
            toast.success('Integrante removido.');
            setAlvo(null);
          } catch (error) {
            toast.error(toApiError(error).message);
          }
        }}
      />
    </>
  );
}
