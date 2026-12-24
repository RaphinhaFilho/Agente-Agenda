import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { professorService } from '@/services/professorService';
import type { AtualizarProfessorRequest, CriarProfessorRequest } from '@/types/api';

export function useProfessores(enabled = true) {
  return useQuery({
    queryKey: ['professores'],
    queryFn: () => professorService.listar(),
    enabled,
  });
}

export function useProfessor(id?: number) {
  return useQuery({
    queryKey: ['professores', id],
    queryFn: () => professorService.buscarPorId(id!),
    enabled: Boolean(id),
  });
}

export function useCriarProfessor() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CriarProfessorRequest) => professorService.criar(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['professores'] });
    },
  });
}

export function useAtualizarProfessor() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: AtualizarProfessorRequest }) =>
      professorService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['professores'] });
    },
  });
}

export function useRemoverProfessor() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => professorService.remover(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['professores'] });
    },
  });
}
