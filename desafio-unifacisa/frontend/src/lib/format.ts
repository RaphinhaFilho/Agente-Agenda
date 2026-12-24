import { format, parseISO } from 'date-fns';
import { ptBR } from 'date-fns/locale';

export function formatarData(valor?: string | null) {
  if (!valor) {
    return '—';
  }
  try {
    return format(parseISO(valor), "dd/MM/yyyy HH:mm", { locale: ptBR });
  } catch {
    return valor;
  }
}

export function rotuloPerfil(perfil: string) {
  if (perfil === 'ADMIN') return 'Administrador';
  if (perfil === 'PROFESSOR') return 'Professor';
  if (perfil === 'ALUNO') return 'Aluno';
  return perfil;
}
