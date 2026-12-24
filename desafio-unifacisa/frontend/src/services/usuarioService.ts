import { api } from '@/lib/api';
import type {
  AtualizarUsuarioRequest,
  CriarUsuarioRequest,
  PerfilUsuario,
  UsuarioResponse,
} from '@/types/api';

export interface ListarUsuariosParams {
  perfil?: PerfilUsuario;
  ativo?: boolean;
  busca?: string;
}

export const usuarioService = {
  listar(params?: ListarUsuariosParams) {
    return api
      .get<UsuarioResponse[]>('/api/v1/usuarios', { params })
      .then((res) => res.data);
  },
  buscarPorId(id: number) {
    return api.get<UsuarioResponse>(`/api/v1/usuarios/${id}`).then((res) => res.data);
  },
  criar(payload: CriarUsuarioRequest) {
    return api.post<UsuarioResponse>('/api/v1/usuarios', payload).then((res) => res.data);
  },
  atualizar(id: number, payload: AtualizarUsuarioRequest) {
    return api.put<UsuarioResponse>(`/api/v1/usuarios/${id}`, payload).then((res) => res.data);
  },
  inativar(id: number) {
    return api.delete<UsuarioResponse>(`/api/v1/usuarios/${id}`).then((res) => res.data);
  },
};
