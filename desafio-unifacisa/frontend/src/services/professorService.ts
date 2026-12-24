import { api } from '@/lib/api';
import type {
  AtualizarProfessorRequest,
  CriarProfessorRequest,
  ProfessorResponse,
} from '@/types/api';

export const professorService = {
  listar() {
    return api.get<ProfessorResponse[]>('/api/v1/professores').then((res) => res.data);
  },
  buscarPorId(id: number) {
    return api.get<ProfessorResponse>(`/api/v1/professores/${id}`).then((res) => res.data);
  },
  criar(payload: CriarProfessorRequest) {
    return api.post<ProfessorResponse>('/api/v1/professores', payload).then((res) => res.data);
  },
  atualizar(id: number, payload: AtualizarProfessorRequest) {
    return api.put<ProfessorResponse>(`/api/v1/professores/${id}`, payload).then((res) => res.data);
  },
  remover(id: number) {
    return api.delete<ProfessorResponse>(`/api/v1/professores/${id}`).then((res) => res.data);
  },
};
