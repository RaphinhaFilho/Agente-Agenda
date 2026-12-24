export function destinoVoltar(pathname: string): string | null {
  if (pathname === '/acesso-negado') {
    return '/dashboard';
  }

  const regras: Array<[RegExp, string]> = [
    [/^\/usuarios\/(novo|\d+\/editar)$/, '/usuarios'],
    [/^\/alunos\/(novo|\d+\/editar)$/, '/alunos'],
    [/^\/professores\/(novo|\d+\/editar)$/, '/professores'],
    [/^\/turmas\/\d+\/alunos$/, '/turmas'],
    [/^\/turmas\/(nova|\d+\/editar)$/, '/turmas'],
    [/^\/grupos\/novo$/, '/grupos'],
    [/^\/grupos\/\d+\/editar$/, '/grupos'],
    [/^\/grupos\/\d+$/, '/grupos'],
  ];

  for (const [regex, destino] of regras) {
    if (regex.test(pathname)) {
      return destino;
    }
  }

  return null;
}

export function rotuloVoltar(destino: string): string {
  const rotulos: Record<string, string> = {
    '/dashboard': 'Voltar ao dashboard',
    '/usuarios': 'Voltar para usuários',
    '/alunos': 'Voltar para alunos',
    '/professores': 'Voltar para professores',
    '/turmas': 'Voltar para turmas',
    '/grupos': 'Voltar para grupos',
  };
  return rotulos[destino] ?? 'Voltar';
}
