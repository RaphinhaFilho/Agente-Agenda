import axios from 'axios';

export class ApiError extends Error {
  status: number;
  codigo?: string;

  constructor(mensagem: string, status: number, codigo?: string) {
    super(mensagem);
    this.status = status;
    this.codigo = codigo;
  }
}

export function mensagemHttp(status: number, fallback?: string) {
  if (status === 0) {
    return 'API indisponível. Verifique se o backend está em execução.';
  }
  if (fallback) {
    return fallback;
  }
  if (status === 400) return 'Requisição inválida.';
  if (status === 401) return 'Sessão expirada. Faça login novamente.';
  if (status === 403) return 'Você não tem permissão para esta ação.';
  if (status === 404) return 'Registro não encontrado.';
  if (status === 409) return 'Já existe um registro com esses dados.';
  if (status === 422) return 'Não foi possível validar os dados enviados.';
  if (status === 500) return 'Erro interno do servidor. Tente novamente.';
  return 'Não foi possível concluir a operação.';
}

export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) {
    return error;
  }
  if (axios.isAxiosError(error)) {
    const status = error.response?.status ?? 0;
    const data = error.response?.data as { mensagem?: string; codigo?: string } | undefined;
    const mensagem = mensagemHttp(status, data?.mensagem);
    return new ApiError(mensagem, status, data?.codigo);
  }
  return new ApiError('Não foi possível concluir a operação.', 0);
}
