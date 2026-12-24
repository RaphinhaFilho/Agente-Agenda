# Desafio UNIFACISA

API REST para inscrição, organização e avaliação de grupos de projetos acadêmicos da UNIFACISA.

## Stack

- Java 25
- Spring Boot 4.0.8
- Maven
- PostgreSQL
- Spring Data JPA
- Spring Security
- JWT (HS256)
- Flyway
- Lombok

## Pré-requisitos

- JDK 25
- Maven 3.9+
- Docker (opcional, para subir o PostgreSQL)

## Variáveis de ambiente

| Variável | Obrigatória em produção | Descrição |
| --- | --- | --- |
| `DATABASE_URL` | sim | JDBC do PostgreSQL |
| `DATABASE_USERNAME` | sim | Usuário do banco |
| `DATABASE_PASSWORD` | sim | Senha do banco |
| `JWT_SECRET` | sim | Chave HS256 com no mínimo 32 caracteres |
| `JWT_EXPIRATION_MS` | sim | Expiração do token em milissegundos |
| `UNIFACISA_ADMIN_NAME` | sim | Nome do administrador inicial |
| `UNIFACISA_ADMIN_EMAIL` | sim | E-mail do administrador inicial |
| `UNIFACISA_ADMIN_PASSWORD` | sim | Senha do administrador inicial |
| `SERVER_PORT` | não | Porta HTTP. Padrão: `8080` |
| `APP_STORAGE_PROJECTS_DIRECTORY` | não | Diretório dos PDFs dos projetos. Padrão: `./storage/projects` |
| `APP_STORAGE_MAX_FILE_SIZE_BYTES` | não | Tamanho máximo do PDF em bytes. Padrão: `10485760` |
| `SPRING_PROFILES_ACTIVE` | sim em produção | Use `prod` em produção |

O administrador inicial só é criado se o e-mail configurado ainda não existir. A senha é persistida com BCrypt e não é escrita em logs.

### Desenvolvimento

O perfil `dev` é o padrão local e usa valores apenas para desenvolvimento:

- JWT: `dev-only-local-jwt-secret-min-32-chars`
- Admin: `admin@unifacisa.edu.br` / `admin-local-dev`

Esses valores não devem ser usados em produção. Em produção, ative o perfil `prod` e defina todas as variáveis acima, sem fallback de segredos.

## Banco de dados

```bash
docker compose up -d
```

Configuração padrão:

- host: `localhost`
- porta: `5432`
- database: `desafio_unifacisa`
- usuário: `guardiao`
- senha: `guardiao`

## Build

```bash
mvn clean package -DskipTests
```

## Testes

```bash
mvn test
```

## Execução

Com o PostgreSQL em execução:

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Frontend

Interface administrativa em React + TypeScript, na pasta `frontend/`.

```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

A interface sobe em `http://localhost:5173` e consome a API em `VITE_API_URL` (padrão: `http://localhost:8080`).

Documentação completa: `frontend/README.md`.

## Endpoints de autenticação

Health check:

```bash
curl http://localhost:8080/api/v1/health
```

Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@unifacisa.edu.br","senha":"admin-local-dev"}'
```

Usuário autenticado:

```bash
curl http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer <token>"
```

## CRUD de usuários

Somente o perfil `ADMIN` pode cadastrar, listar, consultar, atualizar e inativar usuários.

Perfis permitidos: `ADMIN`, `PROFESSOR` e `ALUNO`.

O e-mail é único, normalizado em minúsculas e não diferencia maiúsculas/minúsculas. A senha é persistida com BCrypt e nunca é retornada nas respostas.

`DELETE /api/v1/usuarios/{id}` realiza exclusão lógica: o registro permanece no banco e `ativo` passa a `false`. Usuários inativos não conseguem autenticar.

### Cadastrar

```bash
curl -X POST http://localhost:8080/api/v1/usuarios \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "email": "joao.silva@unifacisa.edu.br",
    "senha": "senha-local",
    "perfil": "ALUNO",
    "ativo": true
  }'
```

### Listar

```bash
curl "http://localhost:8080/api/v1/usuarios?perfil=PROFESSOR&ativo=true&busca=joao" \
  -H "Authorization: Bearer <token-admin>"
```

### Consultar por ID

```bash
curl http://localhost:8080/api/v1/usuarios/1 \
  -H "Authorization: Bearer <token-admin>"
```

### Atualizar

Se `senha` não for enviada, a senha atual é mantida.

```bash
curl -X PUT http://localhost:8080/api/v1/usuarios/1 \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "email": "joao.silva@unifacisa.edu.br",
    "perfil": "ALUNO",
    "ativo": true
  }'
```

### Inativar

```bash
curl -X DELETE http://localhost:8080/api/v1/usuarios/1 \
  -H "Authorization: Bearer <token-admin>"
```

Exemplo de resposta:

```json
{
  "id": 1,
  "nome": "João Silva",
  "email": "joao.silva@unifacisa.edu.br",
  "perfil": "ALUNO",
  "ativo": false,
  "dataCriacao": "2026-09-17T12:00:00",
  "dataAtualizacao": "2026-09-17T12:30:00"
}
```

## Professores e alunos

`Usuario` continua responsável pelos dados de autenticação: login, e-mail, senha, perfil e status. `Professor` e `Aluno` guardam somente dados acadêmicos e se vinculam obrigatoriamente a um `Usuario` existente.

O login continua sendo feito pela entidade `Usuario`. Nome, e-mail e senha não são duplicados nas entidades acadêmicas.

Regras:

- Um Professor deve estar vinculado a exatamente um Usuario com perfil `PROFESSOR`.
- Um Aluno deve estar vinculado a exatamente um Usuario com perfil `ALUNO`.
- Não é permitido vincular Usuario `ADMIN` a Professor ou Aluno.
- Um Usuario não pode possuir dois cadastros acadêmicos do mesmo tipo.
- A matrícula é obrigatória e única.
- Usuário inativo não pode ser vinculado.
- `DELETE` remove somente o cadastro acadêmico e preserva o `Usuario`.
- O campo `representante` do aluno é controlado pelo ADMIN nesta etapa. Futuramente, o mesmo aluno não poderá ser representante de mais de um grupo.

### Permissões

| Recurso | ADMIN | PROFESSOR | ALUNO |
| --- | --- | --- | --- |
| `POST/GET/PUT/DELETE /api/v1/professores` | sim | não | não |
| `POST/PUT/DELETE /api/v1/alunos` | sim | não | não |
| `GET /api/v1/alunos` | sim | não | não |
| `GET /api/v1/alunos/{id}` | sim | não | somente o próprio cadastro |

### Cadastrar professor

```bash
curl -X POST http://localhost:8080/api/v1/professores \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": 2,
    "matricula": "PRF-001",
    "curso": "Engenharia de Software"
  }'
```

```json
{
  "id": 1,
  "usuarioId": 2,
  "nome": "Ana Professora",
  "email": "ana.prof@unifacisa.edu.br",
  "matricula": "PRF-001",
  "curso": "Engenharia de Software",
  "ativo": true,
  "dataCriacao": "2026-09-17T12:00:00",
  "dataAtualizacao": "2026-09-17T12:00:00"
}
```

### Listar, consultar, atualizar e remover professor

```bash
curl http://localhost:8080/api/v1/professores \
  -H "Authorization: Bearer <token-admin>"

curl http://localhost:8080/api/v1/professores/1 \
  -H "Authorization: Bearer <token-admin>"

curl -X PUT http://localhost:8080/api/v1/professores/1 \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{"matricula": "PRF-001-A", "curso": "Direito"}'

curl -X DELETE http://localhost:8080/api/v1/professores/1 \
  -H "Authorization: Bearer <token-admin>"
```

### Cadastrar aluno

```bash
curl -X POST http://localhost:8080/api/v1/alunos \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": 3,
    "matricula": "ALU-001",
    "curso": "Sistemas de Informação",
    "periodo": 3,
    "representante": false
  }'
```

```json
{
  "id": 1,
  "usuarioId": 3,
  "nome": "João Aluno",
  "email": "joao.aluno@unifacisa.edu.br",
  "matricula": "ALU-001",
  "curso": "Sistemas de Informação",
  "periodo": 3,
  "representante": false,
  "ativo": true,
  "dataCriacao": "2026-09-17T12:00:00",
  "dataAtualizacao": "2026-09-17T12:00:00"
}
```

### Listar, consultar, atualizar e remover aluno

```bash
curl http://localhost:8080/api/v1/alunos \
  -H "Authorization: Bearer <token-admin>"

curl http://localhost:8080/api/v1/alunos/1 \
  -H "Authorization: Bearer <token-admin>"

curl -X PUT http://localhost:8080/api/v1/alunos/1 \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "matricula": "ALU-001-A",
    "curso": "Ciência da Computação",
    "periodo": 5,
    "representante": true
  }'

curl -X DELETE http://localhost:8080/api/v1/alunos/1 \
  -H "Authorization: Bearer <token-admin>"
```

## Turmas

Uma Turma organiza a oferta acadêmica e terá grupos de alunos em etapas futuras. Cada Turma possui exatamente um Professor responsável. Um Professor pode ser responsável por várias Turmas.

O vínculo com o Professor é obrigatório. O Professor deve existir, estar ativo no `Usuario` vinculado e possuir perfil `PROFESSOR`. O código da Turma é único.

`DELETE /api/v1/turmas/{id}` realiza exclusão lógica: o registro permanece no banco e `ativa` passa a `false`. O Professor responsável não é apagado.

### Permissões

| Recurso | ADMIN | PROFESSOR | ALUNO |
| --- | --- | --- | --- |
| CRUD de turmas | sim | não | não |

### Cadastrar

```bash
curl -X POST http://localhost:8080/api/v1/turmas \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Projeto Integrador I",
    "codigo": "TUR-2026-1",
    "curso": "Sistemas de Informação",
    "periodo": 5,
    "ano": 2026,
    "semestre": 1,
    "professorResponsavelId": 1,
    "ativa": true
  }'
```

```json
{
  "id": 1,
  "nome": "Projeto Integrador I",
  "codigo": "TUR-2026-1",
  "curso": "Sistemas de Informação",
  "periodo": 5,
  "ano": 2026,
  "semestre": 1,
  "professorResponsavelId": 1,
  "professorNome": "Ana Professora",
  "professorEmail": "ana.prof@unifacisa.edu.br",
  "ativa": true,
  "dataCriacao": "2026-09-17T12:00:00",
  "dataAtualizacao": "2026-09-17T12:00:00"
}
```

### Listar com filtros

Filtros opcionais: `professorResponsavelId`, `ano`, `semestre`, `ativa` e `busca` (nome ou código).

```bash
curl "http://localhost:8080/api/v1/turmas?ano=2026&semestre=2&ativa=true" \
  -H "Authorization: Bearer <token-admin>"
```

### Consultar, atualizar e inativar

```bash
curl http://localhost:8080/api/v1/turmas/1 \
  -H "Authorization: Bearer <token-admin>"

curl -X PUT http://localhost:8080/api/v1/turmas/1 \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Projeto Integrador I",
    "codigo": "TUR-2026-1-A",
    "curso": "Sistemas de Informação",
    "periodo": 6,
    "ano": 2026,
    "semestre": 2,
    "professorResponsavelId": 1,
    "ativa": true
  }'

curl -X DELETE http://localhost:8080/api/v1/turmas/1 \
  -H "Authorization: Bearer <token-admin>"
```

## Grupos

Um Grupo pertence obrigatoriamente a uma Turma ativa e possui exatamente um Aluno representante. O representante entra automaticamente como integrante e é vinculado à turma, se ainda não estiver.

O código do Grupo é único. Um aluno não pode pertencer a dois grupos ativos. Ao inativar o Grupo, o representante fica disponível para outro Grupo.

`DELETE /api/v1/grupos/{id}` realiza exclusão lógica: `ativo` passa a `false`. Turma, Aluno e Usuario são preservados.

### Permissões

| Recurso | ADMIN | PROFESSOR | ALUNO |
| --- | --- | --- | --- |
| CRUD de grupos | sim | não | não |

### Cadastrar

```bash
curl -X POST http://localhost:8080/api/v1/grupos \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Grupo Alpha",
    "codigo": "GRP-001",
    "turmaId": 1,
    "representanteId": 1,
    "ativo": true
  }'
```

```json
{
  "id": 1,
  "nome": "Grupo Alpha",
  "codigo": "GRP-001",
  "turmaId": 1,
  "turmaNome": "Projeto Integrador I",
  "representanteId": 1,
  "representanteNome": "João Aluno",
  "representanteMatricula": "ALU-001",
  "ativo": true,
  "dataCriacao": "2026-09-17T12:00:00",
  "dataAtualizacao": "2026-09-17T12:00:00"
}
```

### Listar com filtros

Filtros opcionais: `turmaId`, `representanteId`, `ativo` e `busca` (nome ou código).

```bash
curl "http://localhost:8080/api/v1/grupos?turmaId=1&ativo=true" \
  -H "Authorization: Bearer <token-admin>"
```

### Consultar, atualizar e inativar

```bash
curl http://localhost:8080/api/v1/grupos/1 \
  -H "Authorization: Bearer <token-admin>"

curl -X PUT http://localhost:8080/api/v1/grupos/1 \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Grupo Alpha",
    "codigo": "GRP-001-A",
    "turmaId": 1,
    "representanteId": 2,
    "ativo": true
  }'

curl -X DELETE http://localhost:8080/api/v1/grupos/1 \
  -H "Authorization: Bearer <token-admin>"
```

## Alunos da turma

```bash
curl -X POST http://localhost:8080/api/v1/turmas/1/alunos \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{"alunoId": 1}'

curl http://localhost:8080/api/v1/turmas/1/alunos \
  -H "Authorization: Bearer <token-admin>"
```

## Integrantes, projeto e avaliações

O representante (ou o ADMIN) gerencia integrantes por matrícula. O PDF do projeto é enviado em `multipart/form-data` e gravado em disco, fora do banco.

O aluno autenticado consulta o próprio grupo em `GET /api/v1/meu-grupo`. O professor consulta os grupos em que foi atribuído como avaliador em `GET /api/v1/professor/grupos`. Somente o ADMIN atribui até 3 avaliadores. A nota final é a média das avaliações existentes.

```bash
curl http://localhost:8080/api/v1/meu-grupo \
  -H "Authorization: Bearer <token-aluno>"

curl -X POST http://localhost:8080/api/v1/grupos/1/integrantes \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{"matricula":"ALU-002"}'

curl -X POST http://localhost:8080/api/v1/grupos/1/projeto \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Sistema acadêmico","descricao":"Projeto do grupo"}'

curl -X POST http://localhost:8080/api/v1/grupos/1/avaliadores \
  -H "Authorization: Bearer <token-admin>" \
  -H "Content-Type: application/json" \
  -d '{"professorId":1}'

curl -X POST http://localhost:8080/api/v1/grupos/1/avaliacoes \
  -H "Authorization: Bearer <token-professor>" \
  -H "Content-Type: application/json" \
  -d '{"nota":8.5,"comentario":"Bom trabalho"}'
```

## Estrutura de pacotes

Organização por responsabilidade técnica:

- `controller` — endpoints HTTP
- `service` / `service.impl` — regras de negócio
- `repository` — acesso a dados
- `model.entity` / `model.enums` — entidades e enums
- `dto.request` / `dto.response` — contratos de entrada e saída
- `mapper` — conversão entre entidades e DTOs
- `exception` — exceções e tratamento global
- `config` — configurações da aplicação
- `security` — JWT, filtros e autorização
- `utils` — utilitários compartilhados
