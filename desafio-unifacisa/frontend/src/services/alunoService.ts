import { api } from '@/lib/api';
import type { AlunoResponse, AtualizarAlunoRequest, CriarAlunoRequest } from '@/types/api';

export const alunoService = {
  listar() {
    return api.get<AlunoResponse[]>('/api/v1/alunos').then((res) => res.data);
  },
  buscarPorId(id: number) {
    return api.get<AlunoResponse>(`/api/v1/alunos/${id}`).then((res) => res.data);
  },
  criar(payload: CriarAlunoRequest) {
    return api.post<AlunoResponse>('/api/v1/alunos', payload).then((res) => res.data);
  },
  atualizar(id: number, payload: AtualizarAlunoRequest) {
    return api.put<AlunoResponse>(`/api/v1/alunos/${id}`, payload).then((res) => res.data);
  },
  remover(id: number) {
    return api.delete<AlunoResponse>(`/api/v1/alunos/${id}`).then((res) => res.data);
  },
};
