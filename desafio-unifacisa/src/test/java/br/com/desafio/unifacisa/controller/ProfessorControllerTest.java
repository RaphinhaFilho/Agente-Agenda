package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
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
class ProfessorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Test
    void deveCriarProfessorComUsuarioProfessor() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Ana Professora", "ana.prof@unifacisa.edu.br", "PROFESSOR");

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "usuarioId": %d,
                                  "matricula": "PRF-001",
                                  "curso": "Engenharia de Software"
                                }
                                """.formatted(usuarioId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.nome").value("Ana Professora"))
                .andExpect(jsonPath("$.email").value("ana.prof@unifacisa.edu.br"))
                .andExpect(jsonPath("$.matricula").value("PRF-001"))
                .andExpect(jsonPath("$.curso").value("Engenharia de Software"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveImpedirProfessorComUsuarioAluno() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Aluno", "aluno.prof@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "PRF-002"}
                                """.formatted(usuarioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirProfessorComUsuarioAdmin() throws Exception {
        String token = tokenAdmin();
        Long adminId = usuarioRepository.findByEmail("admin@unifacisa.edu.br").orElseThrow().getId();

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "PRF-003"}
                                """.formatted(adminId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirProfessorDuplicadoParaOMesmoUsuario() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Carlos", "carlos.prof@unifacisa.edu.br", "PROFESSOR");
        criarProfessor(token, usuarioId, "PRF-004");

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "PRF-005"}
                                """.formatted(usuarioId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveImpedirMatriculaFuncionalDuplicada() throws Exception {
        String token = tokenAdmin();
        Long usuario1 = criarUsuario(token, "Prof 1", "prof1@unifacisa.edu.br", "PROFESSOR");
        Long usuario2 = criarUsuario(token, "Prof 2", "prof2@unifacisa.edu.br", "PROFESSOR");
        criarProfessor(token, usuario1, "PRF-006");

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "PRF-006"}
                                """.formatted(usuario2)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveConsultarEAtualizarProfessor() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Beatriz", "beatriz.prof@unifacisa.edu.br", "PROFESSOR");
        Long professorId = criarProfessor(token, usuarioId, "PRF-007");

        mockMvc.perform(get("/api/v1/professores/" + professorId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("PRF-007"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        mockMvc.perform(put("/api/v1/professores/" + professorId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricula": "PRF-007-A", "curso": "Direito"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("PRF-007-A"))
                .andExpect(jsonPath("$.curso").value("Direito"));
    }

    @Test
    void deveRemoverProfessorSemApagarUsuario() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Diego", "diego.prof@unifacisa.edu.br", "PROFESSOR");
        Long professorId = criarProfessor(token, usuarioId, "PRF-008");

        mockMvc.perform(delete("/api/v1/professores/" + professorId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(professorId));

        assertThat(usuarioRepository.findById(usuarioId)).isPresent();
        assertThat(professorRepository.findById(professorId)).isEmpty();
    }

    @Test
    void deveImpedirVinculoDeUsuarioInativo() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Inativo", "inativo.prof@unifacisa.edu.br", "PROFESSOR");
        mockMvc.perform(delete("/api/v1/usuarios/" + usuarioId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/professores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "matricula": "PRF-009"}
                                """.formatted(usuarioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Não é permitido vincular um usuário inativo."));
    }

    @Test
    void deveImpedirAtualizacaoComMatriculaDuplicada() throws Exception {
        String token = tokenAdmin();
        Long usuario1 = criarUsuario(token, "Prof A", "prof.a@unifacisa.edu.br", "PROFESSOR");
        Long usuario2 = criarUsuario(token, "Prof B", "prof.b@unifacisa.edu.br", "PROFESSOR");
        criarProfessor(token, usuario1, "PRF-011");
        Long professor2 = criarProfessor(token, usuario2, "PRF-012");

        mockMvc.perform(put("/api/v1/professores/" + professor2)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricula": "PRF-011", "curso": "ADS"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveNegarCrudDeProfessorParaAluno() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Aluno Sem Acesso", "aluno.sem.prof@unifacisa.edu.br", "ALUNO");
        String tokenAluno = tokenDe("aluno.sem.prof@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/professores")
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void deveNegarCrudDeProfessorParaProfessor() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Prof Sem Gestao", "prof.sem.gestao@unifacisa.edu.br", "PROFESSOR");
        String tokenProfessor = tokenDe("prof.sem.gestao@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/professores")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void devePermitirAdminListarProfessoresSemSenha() throws Exception {
        String token = tokenAdmin();
        Long usuarioId = criarUsuario(token, "Elisa", "elisa.prof@unifacisa.edu.br", "PROFESSOR");
        criarProfessor(token, usuarioId, "PRF-010");

        mockMvc.perform(get("/api/v1/professores")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matricula").exists())
                .andExpect(jsonPath("$[0].senha").doesNotExist())
                .andExpect(jsonPath("$[0].password").doesNotExist());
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

    private Long criarProfessor(String token, Long usuarioId, String matricula) throws Exception {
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
}
