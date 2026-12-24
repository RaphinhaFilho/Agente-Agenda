import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { alunoService } from '@/services/alunoService';
import type { AtualizarAlunoRequest, CriarAlunoRequest } from '@/types/api';

export function useAlunos(enabled = true) {
  return useQuery({
    queryKey: ['alunos'],
    queryFn: () => alunoService.listar(),
    enabled,
  });
}

export function useAluno(id?: number) {
  return useQuery({
    queryKey: ['alunos', id],
    queryFn: () => alunoService.buscarPorId(id!),
    enabled: Boolean(id),
  });
}

export function useCriarAluno() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CriarAlunoRequest) => alunoService.criar(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['alunos'] });
    },
  });
}

export function useAtualizarAluno() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: AtualizarAlunoRequest }) =>
      alunoService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['alunos'] });
    },
  });
}

export function useRemoverAluno() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => alunoService.remover(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['alunos'] });
    },
  });
}
