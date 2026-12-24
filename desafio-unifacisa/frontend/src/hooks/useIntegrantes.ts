import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { integranteService } from '@/services/integranteService';
import { meuGrupoService } from '@/services/meuGrupoService';
import type { AdicionarIntegranteRequest } from '@/types/api';

export function useIntegrantes(grupoId?: number, enabled = true) {
  return useQuery({
    queryKey: ['grupos', grupoId, 'integrantes'],
    queryFn: () => integranteService.listar(grupoId!),
    enabled: Boolean(grupoId) && enabled,
  });
}

export function useAdicionarIntegrante(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: AdicionarIntegranteRequest) => integranteService.adicionar(grupoId, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useRemoverIntegrante(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (alunoId: number) => integranteService.remover(grupoId, alunoId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useAdicionarIntegranteMeuGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: AdicionarIntegranteRequest) => meuGrupoService.adicionarIntegrante(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useRemoverIntegranteMeuGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (alunoId: number) => meuGrupoService.removerIntegrante(alunoId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}
