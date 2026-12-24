import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { DataTable } from '@/components/ui/DataTable';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { Modal } from '@/components/ui/Modal';
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { useAlunos, useRemoverAluno } from '@/hooks/useAlunos';
import { toApiError } from '@/lib/errors';
import type { AlunoResponse } from '@/types/api';

export function AlunoListPage() {
  const { data, isLoading, error, refetch } = useAlunos();
  const remover = useRemoverAluno();
  const [busca, setBusca] = useState('');
  const [ativo, setAtivo] = useState<'' | 'true' | 'false'>('');
  const [alvo, setAlvo] = useState<AlunoResponse | null>(null);
  const [detalhe, setDetalhe] = useState<AlunoResponse | null>(null);

  const filtrados = useMemo(() => {
    return (data ?? []).filter((item) => {
      const termo = busca.trim().toLowerCase();
      const bateBusca =
        !termo ||
        item.nome.toLowerCase().includes(termo) ||
        item.email.toLowerCase().includes(termo) ||
        item.matricula.toLowerCase().includes(termo);
      const bateAtivo = ativo === '' || String(item.ativo) === ativo;
      return bateBusca && bateAtivo;
    });
  }, [data, busca, ativo]);

  return (
    <>
      <PageHeader
        title="Alunos"
        description="Cadastro acadêmico vinculado a um usuário com perfil ALUNO."
        actions={
          <Link to="/alunos/novo">
            <Button>Novo aluno</Button>
          </Link>
        }
      />
      <div className="mb-4 grid gap-3 md:grid-cols-2">
        <Input placeholder="Buscar por nome, e-mail ou matrícula" value={busca} onChange={(e) => setBusca(e.target.value)} />
        <Select value={ativo} onChange={(e) => setAtivo(e.target.value as '' | 'true' | 'false')}>
          <option value="">Todos os status</option>
          <option value="true">Ativos</option>
          <option value="false">Inativos</option>
        </Select>
      </div>
      {isLoading ? <LoadingState /> : null}
      {error ? <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} /> : null}
      {!isLoading && !error && filtrados.length === 0 ? (
        <EmptyState title="Nenhum aluno encontrado" />
      ) : null}
      {filtrados.length > 0 ? (
        <DataTable
          dados={filtrados}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'matricula', titulo: 'Matrícula', render: (item) => item.matricula },
            { chave: 'email', titulo: 'E-mail', render: (item) => item.email, esconderEmMobile: true },
            { chave: 'curso', titulo: 'Curso', render: (item) => item.curso, esconderEmMobile: true },
            {
              chave: 'ativo',
              titulo: 'Status',
              render: (item) => <Badge tone={item.ativo ? 'success' : 'danger'}>{item.ativo ? 'Ativo' : 'Inativo'}</Badge>,
            },
          ]}
          acoes={(item) => (
            <div className="flex gap-2">
              <button type="button" className="text-sm font-medium text-navy-800" onClick={() => setDetalhe(item)}>
                Detalhes
              </button>
              <Link to={`/alunos/${item.id}/editar`} className="text-sm font-medium text-brand-600">
                Editar
              </Link>
              <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
                Remover
              </button>
            </div>
          )}
        />
      ) : null}
      <Modal open={Boolean(detalhe)} title="Detalhes do aluno" onClose={() => setDetalhe(null)}>
        {detalhe ? (
          <dl className="grid gap-3 text-sm">
            <div>
              <dt className="text-slate-500">Nome</dt>
              <dd className="font-medium text-navy-900">{detalhe.nome}</dd>
            </div>
            <div>
              <dt className="text-slate-500">E-mail</dt>
              <dd className="font-medium text-navy-900">{detalhe.email}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Matrícula</dt>
              <dd className="font-medium text-navy-900">{detalhe.matricula}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Usuário vinculado</dt>
              <dd className="font-medium text-navy-900">#{detalhe.usuarioId}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Curso</dt>
              <dd className="font-medium text-navy-900">{detalhe.curso}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Período</dt>
              <dd className="font-medium text-navy-900">{detalhe.periodo ?? '—'}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Status</dt>
              <dd>
                <Badge tone={detalhe.ativo ? 'success' : 'danger'}>{detalhe.ativo ? 'Ativo' : 'Inativo'}</Badge>
              </dd>
            </div>
          </dl>
        ) : null}
      </Modal>
      <ConfirmDialog
        open={Boolean(alvo)}
        title="Remover cadastro acadêmico"
        description="O usuário de acesso será preservado. Somente o vínculo acadêmico de aluno será removido."
        confirmLabel="Remover"
        loading={remover.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await remover.mutateAsync(alvo.id);
            toast.success('Cadastro acadêmico removido.');
            setAlvo(null);
          } catch (err) {
            toast.error(toApiError(err).message);
          }
        }}
      />
    </>
  );
}
