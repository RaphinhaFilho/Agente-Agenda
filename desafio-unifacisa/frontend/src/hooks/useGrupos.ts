import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { grupoService, type ListarGruposParams } from '@/services/grupoService';
import type { AtualizarGrupoRequest, CriarGrupoRequest } from '@/types/api';

export function useGrupos(params?: ListarGruposParams, enabled = true) {
  return useQuery({
    queryKey: ['grupos', params],
    queryFn: () => grupoService.listar(params),
    enabled,
  });
}

export function useGrupo(id?: number) {
  return useQuery({
    queryKey: ['grupos', id],
    queryFn: () => grupoService.buscarPorId(id!),
    enabled: Boolean(id),
  });
}

export function useCriarGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CriarGrupoRequest) => grupoService.criar(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
    },
  });
}

export function useAtualizarGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: AtualizarGrupoRequest }) =>
      grupoService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
    },
  });
}

export function useInativarGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => grupoService.inativar(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
    },
  });
}
