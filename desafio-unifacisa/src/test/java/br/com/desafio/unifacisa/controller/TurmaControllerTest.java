package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DesafioUnifacisaApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TurmaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    @Test
    void deveCriarTurmaComProfessorValido() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Ana Professora", "ana.turma@unifacisa.edu.br", "PRF-T01");

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Projeto Integrador I",
                                  "codigo": "TUR-2026-1",
                                  "curso": "Sistemas de Informação",
                                  "periodo": 5,
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(professorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Projeto Integrador I"))
                .andExpect(jsonPath("$.codigo").value("TUR-2026-1"))
                .andExpect(jsonPath("$.curso").value("Sistemas de Informação"))
                .andExpect(jsonPath("$.periodo").value(5))
                .andExpect(jsonPath("$.ano").value(2026))
                .andExpect(jsonPath("$.semestre").value(1))
                .andExpect(jsonPath("$.professorResponsavelId").value(professorId))
                .andExpect(jsonPath("$.professorNome").value("Ana Professora"))
                .andExpect(jsonPath("$.professorEmail").value("ana.turma@unifacisa.edu.br"))
                .andExpect(jsonPath("$.ativa").value(true))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void deveImpedirCriacaoSemProfessor() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Sem Professor",
                                  "codigo": "TUR-SEM-PROF",
                                  "ano": 2026,
                                  "semestre": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveImpedirCriacaoComProfessorInexistente() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Inexistente",
                                  "codigo": "TUR-INEXISTENTE",
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": 999999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PROFESSOR_NAO_ENCONTRADO"));
    }

    @Test
    void deveImpedirCriacaoComUsuarioDePerfilAluno() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Aluno Turma", "aluno.turma@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Aluno",
                                  "codigo": "TUR-ALUNO",
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(usuarioId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PROFESSOR_NAO_ENCONTRADO"));
    }

    @Test
    void deveImpedirCriacaoComUsuarioInativo() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Prof Inativo", "prof.inativo.turma@unifacisa.edu.br", "PROFESSOR");
        Long professorId = criarProfessorParaUsuario(token, usuarioId, "PRF-T02");
        mockMvc.perform(delete("/api/v1/usuarios/" + usuarioId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Inativa",
                                  "codigo": "TUR-INATIVA",
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(professorId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"))
                .andExpect(jsonPath("$.mensagem").value("Não é permitido vincular um professor inativo."));
    }

    @Test
    void deveImpedirCodigoDuplicado() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Carlos", "carlos.turma@unifacisa.edu.br", "PRF-T03");
        criarTurma(token, professorId, "TUR-DUP", "Turma A", 2026, 1);

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma B",
                                  "codigo": "TUR-DUP",
                                  "ano": 2026,
                                  "semestre": 2,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(professorId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveAtualizarTurma() throws Exception {
        String token = tokenAdmin();
        Long professor1 = criarProfessor(token, "Beatriz", "beatriz.turma@unifacisa.edu.br", "PRF-T04");
        Long professor2 = criarProfessor(token, "Diego", "diego.turma@unifacisa.edu.br", "PRF-T05");
        Long turmaId = criarTurma(token, professor1, "TUR-UPD", "Turma Original", 2026, 1);

        mockMvc.perform(put("/api/v1/turmas/" + turmaId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Atualizada",
                                  "codigo": "TUR-UPD-A",
                                  "curso": "Direito",
                                  "periodo": 6,
                                  "ano": 2026,
                                  "semestre": 2,
                                  "professorResponsavelId": %d,
                                  "ativa": true
                                }
                                """.formatted(professor2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Turma Atualizada"))
                .andExpect(jsonPath("$.codigo").value("TUR-UPD-A"))
                .andExpect(jsonPath("$.curso").value("Direito"))
                .andExpect(jsonPath("$.periodo").value(6))
                .andExpect(jsonPath("$.semestre").value(2))
                .andExpect(jsonPath("$.professorResponsavelId").value(professor2))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveImpedirAtualizacaoComCodigoDuplicado() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Elisa", "elisa.turma@unifacisa.edu.br", "PRF-T06");
        criarTurma(token, professorId, "TUR-COD-1", "Turma 1", 2026, 1);
        Long turma2 = criarTurma(token, professorId, "TUR-COD-2", "Turma 2", 2026, 2);

        mockMvc.perform(put("/api/v1/turmas/" + turma2)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma 2",
                                  "codigo": "TUR-COD-1",
                                  "ano": 2026,
                                  "semestre": 2,
                                  "professorResponsavelId": %d,
                                  "ativa": true
                                }
                                """.formatted(professorId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveImpedirSemestreInvalido() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Felipe", "felipe.turma@unifacisa.edu.br", "PRF-T07");

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Semestre",
                                  "codigo": "TUR-SEM",
                                  "ano": 2026,
                                  "semestre": 3,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(professorId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveImpedirPeriodoInvalido() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Gabriela", "gabriela.turma@unifacisa.edu.br", "PRF-T08");

        mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Periodo",
                                  "codigo": "TUR-PER",
                                  "periodo": 21,
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(professorId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveConsultarTurmaPorId() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Helena", "helena.turma@unifacisa.edu.br", "PRF-T09");
        Long turmaId = criarTurma(token, professorId, "TUR-GET", "Turma Consulta", 2026, 1);

        mockMvc.perform(get("/api/v1/turmas/" + turmaId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(turmaId))
                .andExpect(jsonPath("$.codigo").value("TUR-GET"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveListarEFiltrarTurmas() throws Exception {
        String token = tokenAdmin();
        Long professor1 = criarProfessor(token, "Igor", "igor.turma@unifacisa.edu.br", "PRF-T10");
        Long professor2 = criarProfessor(token, "Julia", "julia.turma@unifacisa.edu.br", "PRF-T11");
        criarTurma(token, professor1, "TUR-FILTRO-A", "Algoritmos", 2026, 1);
        criarTurma(token, professor2, "TUR-FILTRO-B", "Banco de Dados", 2025, 2);

        mockMvc.perform(get("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").exists())
                .andExpect(jsonPath("$[0].senha").doesNotExist());

        mockMvc.perform(get("/api/v1/turmas")
                        .param("ano", "2026")
                        .param("semestre", "1")
                        .param("ativa", "true")
                        .param("professorResponsavelId", String.valueOf(professor1))
                        .param("busca", "Algoritmos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("TUR-FILTRO-A"));
    }

    @Test
    void deveInativarTurmaSemApagarProfessor() throws Exception {
        String token = tokenAdmin();
        Long professorId = criarProfessor(token, "Karla", "karla.turma@unifacisa.edu.br", "PRF-T12");
        Long turmaId = criarTurma(token, professorId, "TUR-DEL", "Turma Inativar", 2026, 1);

        mockMvc.perform(delete("/api/v1/turmas/" + turmaId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(turmaId))
                .andExpect(jsonPath("$.ativa").value(false))
                .andExpect(jsonPath("$.senha").doesNotExist());

        assertThat(turmaRepository.findById(turmaId)).isPresent();
        assertThat(turmaRepository.findById(turmaId).orElseThrow().getAtiva()).isFalse();
        assertThat(professorRepository.findById(professorId)).isPresent();
    }

    @Test
    void deveNegarAcessoParaProfessor() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Prof Sem Turma", "prof.sem.turma@unifacisa.edu.br", "PROFESSOR");
        String tokenProfessor = tokenDe("prof.sem.turma@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/turmas")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void deveNegarAcessoParaAluno() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Aluno Sem Turma", "aluno.sem.turma@unifacisa.edu.br", "ALUNO");
        String tokenAluno = tokenDe("aluno.sem.turma@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/turmas")
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void deveExigirAutenticacao() throws Exception {
        mockMvc.perform(get("/api/v1/turmas"))
                .andExpect(status().isUnauthorized());
    }

    private String tokenAdmin() throws Exception {
        return tokenDe("admin@unifacisa.edu.br");
    }

    private String tokenDe(String email) throws Exception {
        String senha = "admin@unifacisa.edu.br".equals(email) ? "admin-local-dev" : "senha-aluno";
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","senha":"%s"}
                                """.formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(login.getResponse().getContentAsString(), "$.token");
    }

    private Long criarUsuario(String token, String nome, String email, String perfil) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "%s",
                                  "email": "%s",
                                  "senha": "senha-aluno",
                                  "perfil": "%s"
                                }
                                """.formatted(nome, email, perfil)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarProfessor(String token, String nome, String email, String matricula) throws Exception {
        Long usuarioId = criarUsuario(token, nome, email, "PROFESSOR");
        return criarProfessorParaUsuario(token, usuarioId, matricula);
    }

    private Long criarProfessorParaUsuario(String token, Long usuarioId, String matricula) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "%s"}
                                """.formatted(usuarioId, matricula)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarTurma(String token, Long professorId, String codigo, String nome, int ano, int semestre) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "%s",
                                  "codigo": "%s",
                                  "ano": %d,
                                  "semestre": %d,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(nome, codigo, ano, semestre, professorId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
