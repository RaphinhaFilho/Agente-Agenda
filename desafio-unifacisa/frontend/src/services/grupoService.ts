import { api } from '@/lib/api';
import type { AtualizarGrupoRequest, CriarGrupoRequest, GrupoResponse } from '@/types/api';

export interface ListarGruposParams {
  turmaId?: number;
  representanteId?: number;
  ativo?: boolean;
  busca?: string;
}

export const grupoService = {
  listar(params?: ListarGruposParams) {
    return api.get<GrupoResponse[]>('/api/v1/grupos', { params }).then((res) => res.data);
  },
  buscarPorId(id: number) {
    return api.get<GrupoResponse>(`/api/v1/grupos/${id}`).then((res) => res.data);
  },
  criar(payload: CriarGrupoRequest) {
    return api.post<GrupoResponse>('/api/v1/grupos', payload).then((res) => res.data);
  },
  atualizar(id: number, payload: AtualizarGrupoRequest) {
    return api.put<GrupoResponse>(`/api/v1/grupos/${id}`, payload).then((res) => res.data);
  },
  inativar(id: number) {
    return api.delete<GrupoResponse>(`/api/v1/grupos/${id}`).then((res) => res.data);
  },
};
