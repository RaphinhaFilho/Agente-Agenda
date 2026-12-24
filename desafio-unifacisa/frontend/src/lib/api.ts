import axios, { type AxiosError } from 'axios';
import { clearToken, getToken } from '@/lib/auth-storage';
import { ApiError, mensagemHttp } from '@/lib/errors';

const envUrl = import.meta.env.VITE_API_URL;
const baseURL = envUrl && envUrl.trim().length > 0 ? envUrl.trim() : '';

export const api = axios.create({
  baseURL,
});

let onUnauthorized: (() => void) | null = null;

export function setUnauthorizedHandler(handler: (() => void) | null) {
  onUnauthorized = handler;
}

api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  if (config.data instanceof FormData) {
    delete config.headers['Content-Type'];
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<{ mensagem?: string; codigo?: string }>) => {
    const status = error.response?.status ?? 0;
    const mensagem = mensagemHttp(status, error.response?.data?.mensagem);
    const apiError = new ApiError(mensagem, status, error.response?.data?.codigo);
    const isLogin = error.config?.url?.includes('/auth/login');

    if (status === 401 && !isLogin) {
      const codigo = error.response?.data?.codigo;
      if (codigo === 'TOKEN_EXPIRADO' || codigo === 'TOKEN_INVALIDO') {
        clearToken();
        onUnauthorized?.();
      }
    }

    return Promise.reject(apiError);
  },
);
