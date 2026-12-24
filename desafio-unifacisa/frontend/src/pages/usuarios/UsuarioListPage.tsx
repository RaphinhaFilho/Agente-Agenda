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
import { PageHeader } from '@/components/ui/PageHeader';
import { Select } from '@/components/ui/Select';
import { useAtualizarUsuario, useInativarUsuario, useUsuarios } from '@/hooks/useUsuarios';
import { toApiError } from '@/lib/errors';
import { rotuloPerfil } from '@/lib/format';
import type { PerfilUsuario, UsuarioResponse } from '@/types/api';

export function UsuarioListPage() {
  const [busca, setBusca] = useState('');
  const [perfil, setPerfil] = useState<PerfilUsuario | ''>('');
  const [ativo, setAtivo] = useState<'' | 'true' | 'false'>('');
  const [alvo, setAlvo] = useState<UsuarioResponse | null>(null);
  const params = useMemo(
    () => ({
      busca: busca || undefined,
      perfil: perfil || undefined,
      ativo: ativo === '' ? undefined : ativo === 'true',
    }),
    [busca, perfil, ativo],
  );
  const { data, isLoading, error, refetch } = useUsuarios(params);
  const inativar = useInativarUsuario();
  const atualizar = useAtualizarUsuario();

  return (
    <>
      <PageHeader
        title="Usuários"
        description="Cadastro de acesso à plataforma."
        actions={
          <Link to="/usuarios/novo">
            <Button>Novo usuário</Button>
          </Link>
        }
      />
      <div className="mb-4 grid gap-3 md:grid-cols-3">
        <Input
          placeholder="Buscar por nome ou e-mail"
          value={busca}
          onChange={(event) => setBusca(event.target.value)}
        />
        <Select value={perfil} onChange={(event) => setPerfil(event.target.value as PerfilUsuario | '')}>
          <option value="">Todos os perfis</option>
          <option value="ADMIN">Administrador</option>
          <option value="PROFESSOR">Professor</option>
          <option value="ALUNO">Aluno</option>
        </Select>
        <Select value={ativo} onChange={(event) => setAtivo(event.target.value as '' | 'true' | 'false')}>
          <option value="">Todos os status</option>
          <option value="true">Ativos</option>
          <option value="false">Inativos</option>
        </Select>
      </div>
      {isLoading ? <LoadingState /> : null}
      {error ? <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} /> : null}
      {!isLoading && !error && data?.length === 0 ? (
        <EmptyState title="Nenhum usuário encontrado" description="Ajuste os filtros ou cadastre um novo usuário." />
      ) : null}
      {data && data.length > 0 ? (
        <DataTable
          dados={data}
          chave={(item) => item.id}
          colunas={[
            { chave: 'nome', titulo: 'Nome', render: (item) => item.nome },
            { chave: 'email', titulo: 'E-mail', render: (item) => item.email, esconderEmMobile: true },
            { chave: 'perfil', titulo: 'Perfil', render: (item) => rotuloPerfil(item.perfil) },
            {
              chave: 'ativo',
              titulo: 'Status',
              render: (item) => <Badge tone={item.ativo ? 'success' : 'danger'}>{item.ativo ? 'Ativo' : 'Inativo'}</Badge>,
            },
          ]}
          acoes={(item) => (
            <div className="flex gap-2">
              <Link to={`/usuarios/${item.id}/editar`} className="text-sm font-medium text-brand-600">
                Editar
              </Link>
              {item.ativo ? (
                <button type="button" className="text-sm font-medium text-red-600" onClick={() => setAlvo(item)}>
                  Desativar
                </button>
              ) : (
                <button
                  type="button"
                  className="text-sm font-medium text-brand-600"
                  disabled={atualizar.isPending}
                  onClick={async () => {
                    try {
                      await atualizar.mutateAsync({
                        id: item.id,
                        payload: {
                          nome: item.nome,
                          email: item.email,
                          perfil: item.perfil,
                          ativo: true,
                        },
                      });
                      toast.success('Usuário ativado.');
                    } catch (err) {
                      toast.error(toApiError(err).message);
                    }
                  }}
                >
                  Ativar
                </button>
              )}
            </div>
          )}
        />
      ) : null}
      <ConfirmDialog
        open={Boolean(alvo)}
        title="Desativar usuário"
        description={`O usuário ${alvo?.nome} perderá o acesso ao sistema. Deseja continuar?`}
        confirmLabel="Desativar"
        loading={inativar.isPending}
        onClose={() => setAlvo(null)}
        onConfirm={async () => {
          if (!alvo) return;
          try {
            await inativar.mutateAsync(alvo.id);
            toast.success('Usuário desativado.');
            setAlvo(null);
          } catch (err) {
            toast.error(toApiError(err).message);
          }
        }}
      />
    </>
  );
}
