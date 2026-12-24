import { api } from '@/lib/api';
import type { AvaliacaoResponse, AvaliadorResponse } from '@/types/api';

export const avaliacaoService = {
  listarAvaliadores(grupoId: number) {
    return api.get<AvaliadorResponse[]>(`/api/v1/grupos/${grupoId}/avaliadores`).then((res) => res.data);
  },
  atribuir(grupoId: number, professorId: number) {
    return api
      .post<AvaliadorResponse>(`/api/v1/grupos/${grupoId}/avaliadores`, { professorId })
      .then((res) => res.data);
  },
  removerAvaliador(grupoId: number, professorId: number) {
    return api.delete(`/api/v1/grupos/${grupoId}/avaliadores/${professorId}`).then(() => undefined);
  },
  listar(grupoId: number) {
    return api.get<AvaliacaoResponse[]>(`/api/v1/grupos/${grupoId}/avaliacoes`).then((res) => res.data);
  },
  criar(grupoId: number, payload: { nota: number; comentario?: string }) {
    return api.post<AvaliacaoResponse>(`/api/v1/grupos/${grupoId}/avaliacoes`, payload).then((res) => res.data);
  },
  atualizar(id: number, payload: { nota: number; comentario?: string }) {
    return api.put<AvaliacaoResponse>(`/api/v1/avaliacoes/${id}`, payload).then((res) => res.data);
  },
};
