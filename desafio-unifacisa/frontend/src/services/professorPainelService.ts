import { api } from '@/lib/api';
import type { ProfessorGrupoResponse, ProfessorResponse, TurmaResponse } from '@/types/api';

export const professorPainelService = {
  me() {
    return api.get<ProfessorResponse>('/api/v1/professor/me').then((res) => res.data);
  },
  turmas() {
    return api.get<TurmaResponse[]>('/api/v1/professor/turmas').then((res) => res.data);
  },
  grupos() {
    return api.get<ProfessorGrupoResponse[]>('/api/v1/professor/grupos').then((res) => res.data);
  },
};
