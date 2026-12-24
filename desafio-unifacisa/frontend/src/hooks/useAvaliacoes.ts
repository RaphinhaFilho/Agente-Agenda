import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { avaliacaoService } from '@/services/avaliacaoService';

export function useAvaliadores(grupoId?: number, enabled = true) {
  return useQuery({
    queryKey: ['grupos', grupoId, 'avaliadores'],
    queryFn: () => avaliacaoService.listarAvaliadores(grupoId!),
    enabled: Boolean(grupoId) && enabled,
  });
}

export function useAvaliacoes(grupoId?: number, enabled = true) {
  return useQuery({
    queryKey: ['grupos', grupoId, 'avaliacoes'],
    queryFn: () => avaliacaoService.listar(grupoId!),
    enabled: Boolean(grupoId) && enabled,
  });
}

export function useAtribuirAvaliador(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (professorId: number) => avaliacaoService.atribuir(grupoId, professorId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
    },
  });
}

export function useRemoverAvaliador(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (professorId: number) => avaliacaoService.removerAvaliador(grupoId, professorId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
    },
  });
}

export function useCriarAvaliacao(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: { nota: number; comentario?: string }) => avaliacaoService.criar(grupoId, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['professor'] });
    },
  });
}

export function useAtualizarAvaliacao() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: { nota: number; comentario?: string } }) =>
      avaliacaoService.atualizar(id, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['professor'] });
    },
  });
}
