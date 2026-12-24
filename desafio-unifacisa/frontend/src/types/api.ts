export type PerfilUsuario = 'ADMIN' | 'PROFESSOR' | 'ALUNO';

export interface UsuarioResponse {
  id: number;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
  ativo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEm: number;
  usuario: UsuarioResponse;
}

export interface CriarUsuarioRequest {
  nome: string;
  email: string;
  senha: string;
  perfil: PerfilUsuario;
  ativo?: boolean;
}

export interface AtualizarUsuarioRequest {
  nome: string;
  email: string;
  senha?: string;
  perfil: PerfilUsuario;
  ativo: boolean;
}

export interface AlunoResponse {
  id: number;
  usuarioId: number;
  nome: string;
  email: string;
  matricula: string;
  curso: string;
  periodo: number | null;
  representante: boolean;
  ativo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface CriarAlunoRequest {
  usuarioId: number;
  matricula: string;
  curso: string;
  periodo?: number | null;
  representante?: boolean;
}

export interface AtualizarAlunoRequest {
  matricula: string;
  curso: string;
  periodo?: number | null;
  representante: boolean;
}

export interface ProfessorResponse {
  id: number;
  usuarioId: number;
  nome: string;
  email: string;
  matricula: string;
  curso: string | null;
  ativo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface CriarProfessorRequest {
  usuarioId: number;
  matricula: string;
  curso?: string | null;
}

export interface AtualizarProfessorRequest {
  matricula: string;
  curso?: string | null;
}

export interface TurmaResponse {
  id: number;
  nome: string;
  codigo: string;
  curso: string | null;
  periodo: number | null;
  ano: number;
  semestre: number;
  professorResponsavelId: number;
  professorNome: string;
  professorEmail: string;
  ativa: boolean;
  quantidadeMinimaIntegrantes: number;
  quantidadeMaximaIntegrantes: number;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface CriarTurmaRequest {
  nome: string;
  codigo: string;
  curso?: string | null;
  periodo?: number | null;
  ano: number;
  semestre: number;
  professorResponsavelId: number;
  quantidadeMinimaIntegrantes?: number;
  quantidadeMaximaIntegrantes?: number;
  ativa?: boolean;
}

export interface AtualizarTurmaRequest {
  nome: string;
  codigo: string;
  curso?: string | null;
  periodo?: number | null;
  ano: number;
  semestre: number;
  professorResponsavelId: number;
  quantidadeMinimaIntegrantes?: number;
  quantidadeMaximaIntegrantes?: number;
  ativa: boolean;
}

export interface GrupoResponse {
  id: number;
  nome: string;
  codigo: string;
  turmaId: number;
  turmaNome: string;
  representanteId: number;
  representanteNome: string;
  representanteMatricula: string;
  ativo: boolean;
  quantidadeIntegrantes?: number | null;
  temProjeto?: boolean | null;
  notaFinal?: number | null;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface CriarGrupoRequest {
  nome: string;
  codigo: string;
  turmaId: number;
  representanteId: number;
  ativo?: boolean;
}

export interface AtualizarGrupoRequest {
  nome: string;
  codigo: string;
  turmaId: number;
  representanteId: number;
  ativo: boolean;
}

export interface IntegranteResponse {
  alunoId: number;
  nome: string;
  email: string;
  matricula: string;
  representante: boolean;
  ativo: boolean;
  dataVinculo: string;
}

export interface ProjetoResponse {
  id: number;
  grupoId: number;
  titulo: string;
  descricao: string | null;
  link: string | null;
  nomeArquivo: string | null;
  tipoArquivo: string | null;
  tamanhoArquivo: number | null;
  possuiArquivo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface AdicionarIntegranteRequest {
  matricula: string;
  nome?: string;
  email?: string;
  curso?: string;
  periodo?: number | null;
}

export interface SalvarProjetoRequest {
  titulo: string;
  descricao?: string | null;
  link?: string | null;
}

export interface AvaliacaoResponse {
  id: number;
  grupoId: number;
  professorId: number;
  professorNome: string;
  nota: number;
  comentario: string | null;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface AvaliadorResponse {
  professorId: number;
  nome: string;
  email: string;
  matricula: string;
  dataVinculo: string;
}

export interface MeuGrupoResponse {
  id: number;
  nome: string;
  codigo: string;
  ativo: boolean;
  turmaId: number;
  turmaNome: string;
  turmaCodigo: string;
  representanteId: number;
  representanteNome: string;
  representanteMatricula: string;
  representanteDoAluno: boolean;
  quantidadeIntegrantes: number;
  quantidadeMinimaIntegrantes: number;
  quantidadeMaximaIntegrantes: number;
  integrantes: IntegranteResponse[];
  projeto: ProjetoResponse | null;
  avaliacoes: AvaliacaoResponse[];
  notaFinal: number | null;
}

export interface ProfessorGrupoResponse {
  id: number;
  nome: string;
  codigo: string;
  turmaId: number;
  turmaNome: string;
  representanteNome: string;
  ativo: boolean;
  temProjeto: boolean;
  avaliadoPorMim: boolean;
  minhaNota: number | null;
  notaFinal: number | null;
}

export interface ErroResponse {
  status: number;
  codigo: string;
  mensagem: string;
  timestamp: string;
  path: string;
}

export type Usuario = UsuarioResponse;
export type Aluno = AlunoResponse;
export type Professor = ProfessorResponse;
export type Turma = TurmaResponse;
export type Grupo = GrupoResponse;
