package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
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
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void deveCadastrarUsuarioValidoComoAdmin() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "João Silva",
                                  "email": "Joao.Silva@Unifacisa.edu.br",
                                  "senha": "senha-aluno",
                                  "perfil": "ALUNO"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao.silva@unifacisa.edu.br"))
                .andExpect(jsonPath("$.perfil").value("ALUNO"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.dataCriacao").exists())
                .andExpect(jsonPath("$.dataAtualizacao").exists())
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        Usuario salvo = usuarioRepository.findByEmail("joao.silva@unifacisa.edu.br").orElseThrow();
        assertThat(salvo.getSenha()).startsWith("$2");
        assertThat(passwordEncoder.matches("senha-aluno", salvo.getSenha())).isTrue();
    }

    @Test
    void deveRejeitarCadastroComEmailDuplicado() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Admin Clone",
                                  "email": "admin@unifacisa.edu.br",
                                  "senha": "outra-senha",
                                  "perfil": "ADMIN"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("EMAIL_JA_CADASTRADO"));
    }

    @Test
    void deveRejeitarCadastroComEmailInvalido() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Usuário Inválido",
                                  "email": "email-invalido",
                                  "senha": "senha-aluno",
                                  "perfil": "ALUNO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveConsultarUsuarioPorId() throws Exception {
        String token = tokenAdmin();
        Long id = criarUsuario(token, "Ana Souza", "ana.souza@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(get("/api/v1/usuarios/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("ana.souza@unifacisa.edu.br"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveRetornar404ParaUsuarioInexistente() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(get("/api/v1/usuarios/9999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("USUARIO_NAO_ENCONTRADO"));
    }

    @Test
    void deveListarUsuariosEFiltrarPorPerfilAtivoEBusca() throws Exception {
        String token = tokenAdmin();
        criarUsuario(token, "João Professor", "joao.prof@unifacisa.edu.br", "PROFESSOR");
        criarUsuario(token, "Maria Aluna", "maria.aluna@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].senha").doesNotExist());

        mockMvc.perform(get("/api/v1/usuarios")
                        .param("perfil", "PROFESSOR")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].perfil").value("PROFESSOR"))
                .andExpect(jsonPath("$[?(@.perfil == 'ALUNO')]").isEmpty());

        mockMvc.perform(get("/api/v1/usuarios")
                        .param("ativo", "true")
                        .param("busca", "joao")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("joao.prof@unifacisa.edu.br"))
                .andExpect(jsonPath("$[0].ativo").value(true));
    }

    @Test
    void deveAtualizarUsuarioSemAlterarSenhaQuandoNaoEnviada() throws Exception {
        String token = tokenAdmin();
        Long id = criarUsuario(token, "Carlos Lima", "carlos.lima@unifacisa.edu.br", "ALUNO");
        String hashOriginal = usuarioRepository.findById(id).orElseThrow().getSenha();

        mockMvc.perform(put("/api/v1/usuarios/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Lima Atualizado",
                                  "email": "carlos.lima@unifacisa.edu.br",
                                  "perfil": "PROFESSOR",
                                  "ativo": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Lima Atualizado"))
                .andExpect(jsonPath("$.perfil").value("PROFESSOR"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        assertThat(usuarioRepository.findById(id).orElseThrow().getSenha()).isEqualTo(hashOriginal);
    }

    @Test
    void deveAtualizarUsuarioAlterandoASenha() throws Exception {
        String token = tokenAdmin();
        Long id = criarUsuario(token, "Beatriz Nunes", "beatriz@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(put("/api/v1/usuarios/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Beatriz Nunes",
                                  "email": "beatriz@unifacisa.edu.br",
                                  "senha": "nova-senha",
                                  "perfil": "ALUNO",
                                  "ativo": true
                                }
                                """))
                .andExpect(status().isOk());

        Usuario atualizado = usuarioRepository.findById(id).orElseThrow();
        assertThat(passwordEncoder.matches("nova-senha", atualizado.getSenha())).isTrue();
        assertThat(passwordEncoder.matches("senha-aluno", atualizado.getSenha())).isFalse();
    }

    @Test
    void deveRejeitarAtualizacaoComEmailDuplicado() throws Exception {
        String token = tokenAdmin();
        Long id = criarUsuario(token, "Pedro Alves", "pedro.alves@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(put("/api/v1/usuarios/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Pedro Alves",
                                  "email": "admin@unifacisa.edu.br",
                                  "perfil": "ALUNO",
                                  "ativo": true
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("EMAIL_JA_CADASTRADO"));
    }

    @Test
    void deveInativarUsuarioEImpedirLogin() throws Exception {
        String token = tokenAdmin();
        Long id = criarUsuario(token, "Lucia Rocha", "lucia.rocha@unifacisa.edu.br", "ALUNO");

        mockMvc.perform(delete("/api/v1/usuarios/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.email").value("lucia.rocha@unifacisa.edu.br"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        assertThat(usuarioRepository.findById(id)).isPresent();
        assertThat(usuarioRepository.findById(id).orElseThrow().getAtivo()).isFalse();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"lucia.rocha@unifacisa.edu.br","senha":"senha-aluno"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("USUARIO_INATIVO"));
    }

    @Test
    void deveNegarCrudParaUsuarioComum() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Professor Comum", "prof.comum@unifacisa.edu.br", "PROFESSOR");

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"prof.comum@unifacisa.edu.br","senha":"senha-aluno"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String tokenProfessor = JsonPath.read(login.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenProfessor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Novo",
                                  "email": "novo@unifacisa.edu.br",
                                  "senha": "senha-nova",
                                  "perfil": "ALUNO"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveExigirAutenticacaoNoCrud() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    private String tokenAdmin() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@unifacisa.edu.br","senha":"admin-local-dev"}
                                """))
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
}
