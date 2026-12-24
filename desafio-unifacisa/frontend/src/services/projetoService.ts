import { api } from '@/lib/api';
import type { ProjetoResponse, SalvarProjetoRequest } from '@/types/api';

export const projetoService = {
  consultar(grupoId: number) {
    return api.get<ProjetoResponse>(`/api/v1/grupos/${grupoId}/projeto`).then((res) => res.data);
  },
  criar(grupoId: number, payload: SalvarProjetoRequest) {
    return api.post<ProjetoResponse>(`/api/v1/grupos/${grupoId}/projeto`, payload).then((res) => res.data);
  },
  atualizar(grupoId: number, payload: SalvarProjetoRequest) {
    return api.put<ProjetoResponse>(`/api/v1/grupos/${grupoId}/projeto`, payload).then((res) => res.data);
  },
  enviarArquivo(grupoId: number, arquivo: File) {
    const data = new FormData();
    data.append('arquivo', arquivo);
    return api
      .post<ProjetoResponse>(`/api/v1/grupos/${grupoId}/projeto/arquivo`, data)
      .then((res) => res.data);
  },
  async baixarArquivo(grupoId: number) {
    const res = await api.get<Blob>(`/api/v1/grupos/${grupoId}/projeto/arquivo`, { responseType: 'blob' });
    return res.data;
  },
  removerArquivo(grupoId: number) {
    return api.delete<ProjetoResponse>(`/api/v1/grupos/${grupoId}/projeto/arquivo`).then((res) => res.data);
  },
};
