import { api } from '@/lib/api';
import type { AtualizarTurmaRequest, CriarTurmaRequest, TurmaResponse } from '@/types/api';

export interface ListarTurmasParams {
  professorResponsavelId?: number;
  ano?: number;
  semestre?: number;
  ativa?: boolean;
  busca?: string;
}

export const turmaService = {
  listar(params?: ListarTurmasParams) {
    return api.get<TurmaResponse[]>('/api/v1/turmas', { params }).then((res) => res.data);
  },
  buscarPorId(id: number) {
    return api.get<TurmaResponse>(`/api/v1/turmas/${id}`).then((res) => res.data);
  },
  criar(payload: CriarTurmaRequest) {
    return api.post<TurmaResponse>('/api/v1/turmas', payload).then((res) => res.data);
  },
  atualizar(id: number, payload: AtualizarTurmaRequest) {
    return api.put<TurmaResponse>(`/api/v1/turmas/${id}`, payload).then((res) => res.data);
  },
  inativar(id: number) {
    return api.delete<TurmaResponse>(`/api/v1/turmas/${id}`).then((res) => res.data);
  },
};
