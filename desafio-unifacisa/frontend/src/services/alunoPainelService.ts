import { api } from '@/lib/api';
import type { AlunoResponse } from '@/types/api';

export const alunoPainelService = {
  me() {
    return api.get<AlunoResponse>('/api/v1/aluno/me').then((res) => res.data);
  },
};
