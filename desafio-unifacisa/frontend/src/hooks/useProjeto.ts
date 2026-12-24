import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { meuGrupoService } from '@/services/meuGrupoService';
import { projetoService } from '@/services/projetoService';
import type { SalvarProjetoRequest } from '@/types/api';

export function useProjeto(grupoId?: number, enabled = true) {
  return useQuery({
    queryKey: ['grupos', grupoId, 'projeto'],
    queryFn: () => projetoService.consultar(grupoId!),
    enabled: Boolean(grupoId) && enabled,
    retry: false,
  });
}

export function useSalvarProjeto(grupoId: number, edicao: boolean) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: SalvarProjetoRequest) =>
      edicao ? projetoService.atualizar(grupoId, payload) : projetoService.criar(grupoId, payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useEnviarPdf(grupoId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (arquivo: File) => projetoService.enviarArquivo(grupoId, arquivo),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['grupos'] });
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useMeuGrupo() {
  return useQuery({
    queryKey: ['meu-grupo'],
    queryFn: () => meuGrupoService.consultar(),
    retry: false,
  });
}

export function useSalvarProjetoMeuGrupo(edicao: boolean) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: SalvarProjetoRequest) =>
      edicao ? meuGrupoService.atualizarProjeto(payload) : meuGrupoService.criarProjeto(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}

export function useEnviarPdfMeuGrupo() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (arquivo: File) => meuGrupoService.enviarArquivo(arquivo),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['meu-grupo'] });
    },
  });
}
