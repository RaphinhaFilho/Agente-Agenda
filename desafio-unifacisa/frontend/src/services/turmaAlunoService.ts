import { api } from '@/lib/api';
import type { AlunoResponse } from '@/types/api';

export const turmaAlunoService = {
  listar(turmaId: number) {
    return api.get<AlunoResponse[]>(`/api/v1/turmas/${turmaId}/alunos`).then((res) => res.data);
  },
  vincular(turmaId: number, alunoId: number) {
    return api
      .post<AlunoResponse>(`/api/v1/turmas/${turmaId}/alunos`, { alunoId })
      .then((res) => res.data);
  },
  desvincular(turmaId: number, alunoId: number) {
    return api.delete(`/api/v1/turmas/${turmaId}/alunos/${alunoId}`).then(() => undefined);
  },
};
