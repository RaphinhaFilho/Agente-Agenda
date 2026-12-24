import { api } from '@/lib/api';
import { toApiError } from '@/lib/errors';
import type { AdicionarIntegranteRequest, IntegranteResponse, MeuGrupoResponse, ProjetoResponse, SalvarProjetoRequest } from '@/types/api';

export const meuGrupoService = {
  async consultar() {
    try {
      return (await api.get<MeuGrupoResponse>('/api/v1/meu-grupo')).data;
    } catch (error) {
      const apiError = toApiError(error);
      if (apiError.status === 404) {
        return null;
      }
      throw error;
    }
  },
  adicionarIntegrante(payload: AdicionarIntegranteRequest) {
    return api
      .post<IntegranteResponse>('/api/v1/meu-grupo/integrantes', payload)
      .then((res) => res.data);
  },
  removerIntegrante(alunoId: number) {
    return api.delete(`/api/v1/meu-grupo/integrantes/${alunoId}`).then(() => undefined);
  },
  criarProjeto(payload: SalvarProjetoRequest) {
    return api.post<ProjetoResponse>('/api/v1/meu-grupo/projeto', payload).then((res) => res.data);
  },
  atualizarProjeto(payload: SalvarProjetoRequest) {
    return api.put<ProjetoResponse>('/api/v1/meu-grupo/projeto', payload).then((res) => res.data);
  },
  enviarArquivo(arquivo: File) {
    const data = new FormData();
    data.append('arquivo', arquivo);
    return api.post<ProjetoResponse>('/api/v1/meu-grupo/projeto/arquivo', data).then((res) => res.data);
  },
  async baixarArquivo() {
    const res = await api.get<Blob>('/api/v1/meu-grupo/projeto/arquivo', { responseType: 'blob' });
    return res.data;
  },
};
