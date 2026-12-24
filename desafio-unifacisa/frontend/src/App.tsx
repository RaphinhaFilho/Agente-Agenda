import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Toaster } from 'sonner';
import { ProtectedRoute } from '@/components/routes/ProtectedRoute';
import { RoleRoute } from '@/components/routes/RoleRoute';
import { AuthProvider } from '@/contexts/AuthContext';
import { AppLayout } from '@/layouts/AppLayout';
import { AcessoNegadoPage } from '@/pages/AcessoNegadoPage';
import { DashboardPage } from '@/pages/DashboardPage';
import { LoginPage } from '@/pages/LoginPage';
import { MeuGrupoPage } from '@/pages/MeuGrupoPage';
import { MeuPerfilPage } from '@/pages/MeuPerfilPage';
import { AlunoFormPage } from '@/pages/alunos/AlunoFormPage';
import { AlunoListPage } from '@/pages/alunos/AlunoListPage';
import { AvaliacoesPage } from '@/pages/AvaliacoesPage';
import { GrupoDetalhePage } from '@/pages/grupos/GrupoDetalhePage';
import { GrupoFormPage } from '@/pages/grupos/GrupoFormPage';
import { GrupoListPage } from '@/pages/grupos/GrupoListPage';
import { NotasPage } from '@/pages/NotasPage';
import { ProfessorFormPage } from '@/pages/professores/ProfessorFormPage';
import { ProfessorListPage } from '@/pages/professores/ProfessorListPage';
import { ProjetoPage } from '@/pages/ProjetoPage';
import { TurmaAlunosPage } from '@/pages/turmas/TurmaAlunosPage';
import { TurmaFormPage } from '@/pages/turmas/TurmaFormPage';
import { TurmaListPage } from '@/pages/turmas/TurmaListPage';
import { UsuarioFormPage } from '@/pages/usuarios/UsuarioFormPage';
import { UsuarioListPage } from '@/pages/usuarios/UsuarioListPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 1,
      staleTime: 30_000,
      refetchOnWindowFocus: false,
    },
  },
});

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          <Toaster richColors position="top-right" />
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route element={<ProtectedRoute />}>
              <Route element={<AppLayout />}>
                <Route path="/" element={<Navigate to="/dashboard" replace />} />
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/meu-perfil" element={<MeuPerfilPage />} />
                <Route path="/acesso-negado" element={<AcessoNegadoPage />} />
                <Route element={<RoleRoute perfis={['ADMIN']} />}>
                  <Route path="/usuarios" element={<UsuarioListPage />} />
                  <Route path="/usuarios/novo" element={<UsuarioFormPage />} />
                  <Route path="/usuarios/:id/editar" element={<UsuarioFormPage />} />
                  <Route path="/alunos" element={<AlunoListPage />} />
                  <Route path="/alunos/novo" element={<AlunoFormPage />} />
                  <Route path="/alunos/:id/editar" element={<AlunoFormPage />} />
                  <Route path="/professores" element={<ProfessorListPage />} />
                  <Route path="/professores/novo" element={<ProfessorFormPage />} />
                  <Route path="/professores/:id/editar" element={<ProfessorFormPage />} />
                  <Route path="/turmas" element={<TurmaListPage />} />
                  <Route path="/turmas/nova" element={<TurmaFormPage />} />
                  <Route path="/turmas/:id/editar" element={<TurmaFormPage />} />
                  <Route path="/turmas/:id/alunos" element={<TurmaAlunosPage />} />
                  <Route path="/grupos/novo" element={<GrupoFormPage />} />
                  <Route path="/grupos/:id/editar" element={<GrupoFormPage />} />
                </Route>
                <Route element={<RoleRoute perfis={['ADMIN', 'PROFESSOR']} />}>
                  <Route path="/grupos" element={<GrupoListPage />} />
                  <Route path="/grupos/:id" element={<GrupoDetalhePage />} />
                </Route>
                <Route element={<RoleRoute perfis={['PROFESSOR']} />}>
                  <Route path="/avaliacoes" element={<AvaliacoesPage />} />
                </Route>
                <Route element={<RoleRoute perfis={['ALUNO']} />}>
                  <Route path="/meu-grupo" element={<MeuGrupoPage />} />
                  <Route path="/projeto" element={<ProjetoPage />} />
                  <Route path="/notas" element={<NotasPage />} />
                </Route>
              </Route>
            </Route>
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
