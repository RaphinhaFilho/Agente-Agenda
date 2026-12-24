import { api } from '@/lib/api';
import type { LoginRequest, LoginResponse, UsuarioResponse } from '@/types/api';

export const authService = {
  login(payload: LoginRequest) {
    return api.post<LoginResponse>('/api/v1/auth/login', payload).then((res) => res.data);
  },
  me() {
    return api.get<UsuarioResponse>('/api/v1/auth/me').then((res) => res.data);
  },
};
