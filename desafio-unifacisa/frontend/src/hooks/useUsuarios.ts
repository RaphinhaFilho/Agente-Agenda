import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { usuarioService, type ListarUsuariosParams } from '@/services/usuarioService';
import type { AtualizarUsuarioRequest, CriarUsuarioRequest } from '@/types/api';

export function useUsuarios(params?: ListarUsuariosParams) {
  return useQuery({
    queryKey: ['usuarios', params],
    queryFn: () => usuarioService.listar(params),
  });
}

export function useUsuario(id?: number) {
  return useQuery({
    queryKey: ['usuarios', id],
    queryFn: () => usuarioService.buscarPorId(id!),
    enabled: Boolean(id),
  });
}

export function useCriarUsuario() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CriarUsuarioRequest) => usuarioService.criar(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['usuarios'] });
    },
  });
}

export function useAtualizarUsuario() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: AtualizarUsuarioRequest }) =>
      usuarioService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['usuarios'] });
    },
  });
}

export function useInativarUsuario() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => usuarioService.inativar(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['usuarios'] });
    },
  });
}
