# Frontend — Desafio UNIFACISA

Interface administrativa da plataforma de grupos e projetos acadêmicos.

## Stack

- React 19 + TypeScript
- Vite
- React Router
- Axios
- TanStack React Query
- React Hook Form + Zod
- Tailwind CSS
- Lucide React
- Sonner

## Instalação

```bash
cd frontend
npm install
```

## Variável de ambiente

Copie `.env.example` para `.env`:

```
VITE_API_URL=http://localhost:8080
```

O backend precisa estar em execução na porta 8080, com PostgreSQL no ar.

## Execução

```bash
npm run dev
```

A aplicação sobe em `http://localhost:5173`.

## Build

```bash
npm run build
```

## Perfis

| Perfil | Acesso no frontend |
| --- | --- |
| `ADMIN` | Dashboard, usuários, alunos, professores, turmas, grupos e perfil |
| `PROFESSOR` | Dashboard, grupos, avaliações e perfil |
| `ALUNO` | Dashboard, meu grupo, projeto, notas e perfil |

O login usa `POST /api/v1/auth/login`. Em desenvolvimento local, o administrador inicial é `admin@unifacisa.edu.br` / `admin-local-dev`.

## Estrutura de pastas

```
src/
  components/   UI, layout e rotas protegidas
  contexts/     autenticação
  hooks/        React Query
  layouts/
  lib/          Axios, erros e formatação
  pages/
  services/     chamadas da API
  types/
```

## Endpoints consumidos

- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET/POST/PUT/DELETE /api/v1/usuarios`
- `GET/POST/PUT/DELETE /api/v1/alunos`
- `GET /api/v1/aluno/me`
- `GET/POST/PUT/DELETE /api/v1/professores`
- `GET /api/v1/professor/me|turmas|grupos`
- `GET/POST/PUT/DELETE /api/v1/turmas`
- `GET/POST/DELETE /api/v1/turmas/{id}/alunos`
- `GET/POST/PUT/DELETE /api/v1/grupos`
- `GET/POST/DELETE /api/v1/grupos/{id}/integrantes`
- `GET/POST/PUT /api/v1/grupos/{id}/projeto` e `/arquivo`
- `GET/POST/DELETE /api/v1/grupos/{id}/avaliadores`
- `GET/POST /api/v1/grupos/{id}/avaliacoes`
- `PUT /api/v1/avaliacoes/{id}`
- `GET /api/v1/meu-grupo` e rotas aninhadas de integrantes/projeto

## Limitações atuais

- Não há endpoint dedicado de estatísticas. O dashboard calcula totais a partir das listagens reais.
- Não há edição do próprio perfil. `/meu-perfil` é somente leitura via `/auth/me`.
- O professor avalia somente grupos aos quais o ADMIN o atribuiu como avaliador, no máximo 3 por grupo.
