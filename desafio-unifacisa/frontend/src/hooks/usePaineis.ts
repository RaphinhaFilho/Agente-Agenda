import { useQuery } from '@tanstack/react-query';
import { professorPainelService } from '@/services/professorPainelService';
import { alunoPainelService } from '@/services/alunoPainelService';

export function useProfessorMe() {
  return useQuery({
    queryKey: ['professor', 'me'],
    queryFn: () => professorPainelService.me(),
  });
}

export function useProfessorTurmas() {
  return useQuery({
    queryKey: ['professor', 'turmas'],
    queryFn: () => professorPainelService.turmas(),
  });
}

export function useProfessorGrupos() {
  return useQuery({
    queryKey: ['professor', 'grupos'],
    queryFn: () => professorPainelService.grupos(),
  });
}

export function useAlunoMe(enabled = true) {
  return useQuery({
    queryKey: ['aluno', 'me'],
    queryFn: () => alunoPainelService.me(),
    enabled,
    retry: false,
  });
}
