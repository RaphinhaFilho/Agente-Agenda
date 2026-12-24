package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DesafioUnifacisaApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxoAcademicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveConcluirFluxoDeGrupoProjetoEAvaliacao() throws Exception {
        String admin = tokenDe("admin@unifacisa.edu.br", "admin-local-dev");

        Long professorUsuario = criarUsuario(admin, "Prof Avaliador", "prof.fluxo@unifacisa.edu.br", "PROFESSOR");
        Long professorId = criarProfessor(admin, professorUsuario, "PRF-FLX");
        Long alunoRepUsuario = criarUsuario(admin, "Aluno Rep", "rep.fluxo@unifacisa.edu.br", "ALUNO");
        Long alunoRepId = criarAluno(admin, alunoRepUsuario, "ALU-REP");
        Long alunoIntUsuario = criarUsuario(admin, "Aluno Int", "int.fluxo@unifacisa.edu.br", "ALUNO");
        Long alunoIntId = criarAluno(admin, alunoIntUsuario, "ALU-INT");
        Long turmaId = criarTurma(admin, professorId, "TUR-FLX");

        mockMvc.perform(post("/api/v1/turmas/" + turmaId + "/alunos")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alunoId\": %d}".formatted(alunoIntId)))
                .andExpect(status().isCreated());

        Long grupoId = criarGrupo(admin, turmaId, alunoRepId, "GRP-FLX");

        mockMvc.perform(get("/api/v1/turmas/" + turmaId + "/alunos")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(alunoRepId)).exists())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(alunoIntId)).exists());

        String tokenRep = tokenDe("rep.fluxo@unifacisa.edu.br", "senha-aluno");
        mockMvc.perform(get("/api/v1/meu-grupo")
                        .header("Authorization", "Bearer " + tokenRep))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("GRP-FLX"))
                .andExpect(jsonPath("$.representanteDoAluno").value(true));

        mockMvc.perform(post("/api/v1/meu-grupo/integrantes")
                        .header("Authorization", "Bearer " + tokenRep)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricula\":\"ALU-INT\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matricula").value("ALU-INT"));

        mockMvc.perform(post("/api/v1/meu-grupo/integrantes")
                        .header("Authorization", "Bearer " + tokenRep)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "matricula": "ALU-NOVO",
                                  "nome": "Carla Nova",
                                  "email": "carla.nova@unifacisa.edu.br",
                                  "curso": "ADS"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matricula").value("ALU-NOVO"))
                .andExpect(jsonPath("$.nome").value("Carla Nova"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carla.nova@unifacisa.edu.br\",\"senha\":\"senha-aluno\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/meu-grupo/projeto")
                        .header("Authorization", "Bearer " + tokenRep)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Sistema acadêmico\",\"descricao\":\"Projeto do grupo\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Sistema acadêmico"))
                .andExpect(jsonPath("$.possuiArquivo").value(false));

        MockMultipartFile pdf = new MockMultipartFile(
                "arquivo",
                "projeto.pdf",
                "application/pdf",
                "%PDF-1.4 teste".getBytes()
        );
        mockMvc.perform(multipart("/api/v1/meu-grupo/projeto/arquivo")
                        .file(pdf)
                        .header("Authorization", "Bearer " + tokenRep))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.possuiArquivo").value(true));

        mockMvc.perform(post("/api/v1/grupos/" + grupoId + "/avaliadores")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"professorId\": %d}".formatted(professorId)))
                .andExpect(status().isCreated());

        String tokenProf = tokenDe("prof.fluxo@unifacisa.edu.br", "senha-aluno");
        mockMvc.perform(get("/api/v1/professor/grupos")
                        .header("Authorization", "Bearer " + tokenProf))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("GRP-FLX"))
                .andExpect(jsonPath("$[0].avaliadoPorMim").value(false));

        mockMvc.perform(post("/api/v1/grupos/" + grupoId + "/avaliacoes")
                        .header("Authorization", "Bearer " + tokenProf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\": 8.5, \"comentario\": \"Bom trabalho\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nota").value(8.5));

        mockMvc.perform(get("/api/v1/meu-grupo")
                        .header("Authorization", "Bearer " + tokenRep))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notaFinal").value(8.5))
                .andExpect(jsonPath("$.projeto.possuiArquivo").value(true));

        String tokenInt = tokenDe("int.fluxo@unifacisa.edu.br", "senha-aluno");
        mockMvc.perform(post("/api/v1/meu-grupo/integrantes")
                        .header("Authorization", "Bearer " + tokenInt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricula\":\"ALU-X\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenProf))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar404QuandoAlunoNaoTemGrupo() throws Exception {
        String admin = tokenDe("admin@unifacisa.edu.br", "admin-local-dev");
        Long usuarioId = criarUsuario(admin, "Aluno Sem Grupo Fluxo", "sem.grupo.fluxo@unifacisa.edu.br", "ALUNO");
        criarAluno(admin, usuarioId, "ALU-SEM-GRP");
        String token = tokenDe("sem.grupo.fluxo@unifacisa.edu.br", "senha-aluno");
        mockMvc.perform(get("/api/v1/meu-grupo").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("GRUPO_NAO_ENCONTRADO"));
    }

    private String tokenDe(String email, String senha) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(login.getResponse().getContentAsString(), "$.token");
    }

    private Long criarUsuario(String token, String nome, String email, String perfil) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"%s","email":"%s","senha":"senha-aluno","perfil":"%s"}
                                """.formatted(nome, email, perfil)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarProfessor(String token, Long usuarioId, String matricula) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\": %d, \"matricula\": \"%s\"}".formatted(usuarioId, matricula)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarAluno(String token, Long usuarioId, String matricula) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\": %d, \"matricula\": \"%s\", \"curso\": \"ADS\"}".formatted(usuarioId, matricula)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarTurma(String token, Long professorId, String codigo) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Fluxo",
                                  "codigo": "%s",
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d,
                                  "quantidadeMinimaIntegrantes": 1,
                                  "quantidadeMaximaIntegrantes": 5
                                }
                                """.formatted(codigo, professorId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarGrupo(String token, Long turmaId, Long representanteId, String codigo) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Fluxo",
                                  "codigo": "%s",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(codigo, turmaId, representanteId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
