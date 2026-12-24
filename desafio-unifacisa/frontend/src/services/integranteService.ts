import { api } from '@/lib/api';
import type { AdicionarIntegranteRequest, IntegranteResponse } from '@/types/api';

export const integranteService = {
  listar(grupoId: number) {
    return api.get<IntegranteResponse[]>(`/api/v1/grupos/${grupoId}/integrantes`).then((res) => res.data);
  },
  adicionar(grupoId: number, payload: AdicionarIntegranteRequest) {
    return api
      .post<IntegranteResponse>(`/api/v1/grupos/${grupoId}/integrantes`, payload)
      .then((res) => res.data);
  },
  remover(grupoId: number, alunoId: number) {
    return api.delete(`/api/v1/grupos/${grupoId}/integrantes/${alunoId}`).then(() => undefined);
  },
};
