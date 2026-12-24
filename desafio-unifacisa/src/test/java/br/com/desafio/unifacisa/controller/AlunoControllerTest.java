package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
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
class AlunoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Test
    void deveCriarAlunoComUsuarioAluno() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "João Aluno", "joao.aluno@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "usuarioId": %d,
                                  "matricula": "ALU-001",
                                  "curso": "Sistemas de Informação",
                                  "periodo": 3,
                                  "representante": true
                                }
                                """.formatted(usuarioId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.nome").value("João Aluno"))
                .andExpect(jsonPath("$.matricula").value("ALU-001"))
                .andExpect(jsonPath("$.curso").value("Sistemas de Informação"))
                .andExpect(jsonPath("$.periodo").value(3))
                .andExpect(jsonPath("$.representante").value(true))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveImpedirAlunoComUsuarioProfessor() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Prof", "prof.aluno@unifacisa.edu.br", "PROFESSOR");

        mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "ALU-002", "curso": "ADS"}
                                """.formatted(usuarioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirAlunoComUsuarioAdmin() throws Exception {
        String token = tokenAdmin();
        Long adminId = usuarioRepository.findByEmail("admin@unifacisa.edu.br").orElseThrow().getId();

        mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "ALU-003", "curso": "ADS"}
                                """.formatted(adminId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveImpedirAlunoDuplicadoParaOMesmoUsuario() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Maria", "maria.aluno@unifacisa.edu.br", "ALUNO");
        criarAluno(token, usuarioId, "ALU-004");

        mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "ALU-005", "curso": "ADS"}
                                """.formatted(usuarioId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveImpedirMatriculaDuplicada() throws Exception {
        String token = tokenAdmin();
        Long usuario1 = criarUsuario(token, "Aluno 1", "aluno1@unifacisa.edu.br", "ALUNO");
        Long usuario2 = criarUsuario(token, "Aluno 2", "aluno2@unifacisa.edu.br", "ALUNO");
        criarAluno(token, usuario1, "ALU-006");

        mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "ALU-006", "curso": "ADS"}
                                """.formatted(usuario2)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveConsultarEAtualizarAluno() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Pedro", "pedro.aluno@unifacisa.edu.br", "ALUNO");
        Long alunoId = criarAluno(token, usuarioId, "ALU-007");

        mockMvc.perform(get("/api/v1/alunos/" + alunoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("ALU-007"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        mockMvc.perform(put("/api/v1/alunos/" + alunoId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "matricula": "ALU-007-A",
                                  "curso": "Ciência da Computação",
                                  "periodo": 5,
                                  "representante": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("ALU-007-A"))
                .andExpect(jsonPath("$.curso").value("Ciência da Computação"))
                .andExpect(jsonPath("$.periodo").value(5))
                .andExpect(jsonPath("$.representante").value(true));
    }

    @Test
    void deveRemoverAlunoSemApagarUsuario() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Lucia", "lucia.aluno@unifacisa.edu.br", "ALUNO");
        Long alunoId = criarAluno(token, usuarioId, "ALU-008");

        mockMvc.perform(delete("/api/v1/alunos/" + alunoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertThat(usuarioRepository.findById(usuarioId)).isPresent();
        assertThat(alunoRepository.findById(alunoId)).isEmpty();
    }

    @Test
    void deveImpedirAtualizacaoComMatriculaDuplicada() throws Exception {
        String token = tokenAdmin();
        Long usuario1 = criarUsuario(token, "Aluno A", "aluno.a@unifacisa.edu.br", "ALUNO");
        Long usuario2 = criarUsuario(token, "Aluno B", "aluno.b@unifacisa.edu.br", "ALUNO");
        criarAluno(token, usuario1, "ALU-012");
        Long aluno2 = criarAluno(token, usuario2, "ALU-013");

        mockMvc.perform(put("/api/v1/alunos/" + aluno2)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricula": "ALU-012", "curso": "ADS", "representante": false}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void alunoPodeConsultarSomenteOProprioCadastro() throws Exception {
        String tokenAdmin = tokenAdmin();
        Long usuario1 = criarUsuario(tokenAdmin, "Aluno Um", "aluno.um@unifacisa.edu.br", "ALUNO");
        Long usuario2 = criarUsuario(tokenAdmin, "Aluno Dois", "aluno.dois@unifacisa.edu.br", "ALUNO");
        Long aluno1 = criarAluno(tokenAdmin, usuario1, "ALU-009");
        Long aluno2 = criarAluno(tokenAdmin, usuario2, "ALU-010");

        String tokenAluno = tokenDe("aluno.um@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/alunos/" + aluno1)
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aluno.um@unifacisa.edu.br"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        mockMvc.perform(get("/api/v1/alunos/" + aluno2)
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/alunos")
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());
    }

    @Test
    void professorNaoAcessaCrudDeAluno() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Prof Sem Aluno", "prof.sem.aluno@unifacisa.edu.br", "PROFESSOR");
        String tokenProfessor = tokenDe("prof.sem.aluno@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/alunos")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void adminListaAlunosSemSenha() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Rita", "rita.aluno@unifacisa.edu.br", "ALUNO");
        criarAluno(token, usuarioId, "ALU-011");

        mockMvc.perform(get("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matricula").exists())
                .andExpect(jsonPath("$[0].senha").doesNotExist());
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

    private Long criarAluno(String token, Long usuarioId, String matricula) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/alunos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "%s", "curso": "ADS"}
                                """.formatted(usuarioId, matricula)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
