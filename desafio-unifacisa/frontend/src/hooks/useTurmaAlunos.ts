import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { turmaAlunoService } from '@/services/turmaAlunoService';

export function useAlunosDaTurma(turmaId?: number) {
  return useQuery({
    queryKey: ['turmas', turmaId, 'alunos'],
    queryFn: () => turmaAlunoService.listar(turmaId!),
    enabled: Boolean(turmaId),
  });
}

export function useVincularAlunoTurma(turmaId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (alunoId: number) => turmaAlunoService.vincular(turmaId, alunoId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['turmas', turmaId, 'alunos'] });
    },
  });
}

export function useDesvincularAlunoTurma(turmaId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (alunoId: number) => turmaAlunoService.desvincular(turmaId, alunoId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['turmas', turmaId, 'alunos'] });
    },
  });
}
