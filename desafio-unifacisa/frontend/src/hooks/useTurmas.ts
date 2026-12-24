import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { turmaService, type ListarTurmasParams } from '@/services/turmaService';
import type { AtualizarTurmaRequest, CriarTurmaRequest } from '@/types/api';

export function useTurmas(params?: ListarTurmasParams, enabled = true) {
  return useQuery({
    queryKey: ['turmas', params],
    queryFn: () => turmaService.listar(params),
    enabled,
  });
}

export function useTurma(id?: number) {
  return useQuery({
    queryKey: ['turmas', id],
    queryFn: () => turmaService.buscarPorId(id!),
    enabled: Boolean(id),
  });
}

export function useCriarTurma() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CriarTurmaRequest) => turmaService.criar(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['turmas'] });
    },
  });
}

export function useAtualizarTurma() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: AtualizarTurmaRequest }) =>
      turmaService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['turmas'] });
    },
  });
}

export function useInativarTurma() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => turmaService.inativar(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['turmas'] });
    },
  });
}
