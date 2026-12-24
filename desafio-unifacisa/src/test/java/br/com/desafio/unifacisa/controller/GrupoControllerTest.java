package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.DesafioUnifacisaApplication;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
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
class GrupoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Test
    void deveCriarGrupoComDadosValidos() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Ana", "ana.grupo@unifacisa.edu.br", "PRF-G01",
                "João", "joao.grupo@unifacisa.edu.br", "ALU-G01", "TUR-G01");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Alpha",
                                  "codigo": "GRP-001",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Grupo Alpha"))
                .andExpect(jsonPath("$.codigo").value("GRP-001"))
                .andExpect(jsonPath("$.turmaId").value(cenario.turmaId))
                .andExpect(jsonPath("$.turmaNome").value("Turma Grupo"))
                .andExpect(jsonPath("$.representanteId").value(cenario.alunoId))
                .andExpect(jsonPath("$.representanteNome").value("João"))
                .andExpect(jsonPath("$.representanteMatricula").value("ALU-G01"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void deveImpedirGrupoSemTurma() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof A", "prof.a.grupo@unifacisa.edu.br", "PRF-G02",
                "Aluno A", "aluno.a.grupo@unifacisa.edu.br", "ALU-G02", "TUR-G02");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Sem Turma",
                                  "codigo": "GRP-SEM-TURMA",
                                  "representanteId": %d
                                }
                                """.formatted(cenario.alunoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveImpedirGrupoComTurmaInexistente() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof B", "prof.b.grupo@unifacisa.edu.br", "PRF-G03",
                "Aluno B", "aluno.b.grupo@unifacisa.edu.br", "ALU-G03", "TUR-G03");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Turma Inexistente",
                                  "codigo": "GRP-TURMA-X",
                                  "turmaId": 999999,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.alunoId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("TURMA_NAO_ENCONTRADA"));
    }

    @Test
    void deveImpedirGrupoComTurmaInativa() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof C", "prof.c.grupo@unifacisa.edu.br", "PRF-G04",
                "Aluno C", "aluno.c.grupo@unifacisa.edu.br", "ALU-G04", "TUR-G04");
        mockMvc.perform(delete("/api/v1/turmas/" + cenario.turmaId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Turma Inativa",
                                  "codigo": "GRP-TURMA-INATIVA",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirGrupoSemRepresentante() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof D", "prof.d.grupo@unifacisa.edu.br", "PRF-G05",
                "Aluno D", "aluno.d.grupo@unifacisa.edu.br", "ALU-G05", "TUR-G05");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Sem Representante",
                                  "codigo": "GRP-SEM-REP",
                                  "turmaId": %d
                                }
                                """.formatted(cenario.turmaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void deveImpedirGrupoComAlunoInexistente() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof E", "prof.e.grupo@unifacisa.edu.br", "PRF-G06",
                "Aluno E", "aluno.e.grupo@unifacisa.edu.br", "ALU-G06", "TUR-G06");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Aluno X",
                                  "codigo": "GRP-ALU-X",
                                  "turmaId": %d,
                                  "representanteId": 999999
                                }
                                """.formatted(cenario.turmaId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("ALUNO_NAO_ENCONTRADO"));
    }

    @Test
    void deveImpedirGrupoComUsuarioProfessor() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof F", "prof.f.grupo@unifacisa.edu.br", "PRF-G07",
                "Aluno F", "aluno.f.grupo@unifacisa.edu.br", "ALU-G07", "TUR-G07");
        alterarPerfilUsuario(token, cenario.usuarioAlunoId, "Aluno F", "aluno.f.grupo@unifacisa.edu.br", "PROFESSOR");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Professor",
                                  "codigo": "GRP-PROF",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirGrupoComUsuarioAdmin() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof G", "prof.g.grupo@unifacisa.edu.br", "PRF-G08",
                "Aluno G", "aluno.g.grupo@unifacisa.edu.br", "ALU-G08", "TUR-G08");
        alterarPerfilUsuario(token, cenario.usuarioAlunoId, "Aluno G", "aluno.g.grupo@unifacisa.edu.br", "ADMIN");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Admin",
                                  "codigo": "GRP-ADMIN",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirGrupoComAlunoInativo() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof H", "prof.h.grupo@unifacisa.edu.br", "PRF-G09",
                "Aluno H", "aluno.h.grupo@unifacisa.edu.br", "ALU-G09", "TUR-G09");
        mockMvc.perform(delete("/api/v1/usuarios/" + cenario.usuarioAlunoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Aluno Inativo",
                                  "codigo": "GRP-ALU-INATIVO",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGRA_NEGOCIO"));
    }

    @Test
    void deveImpedirCodigoDuplicado() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof I", "prof.i.grupo@unifacisa.edu.br", "PRF-G10",
                "Aluno I", "aluno.i.grupo@unifacisa.edu.br", "ALU-G10", "TUR-G10");
        Long aluno2 = criarAluno(token, "Aluno I2", "aluno.i2.grupo@unifacisa.edu.br", "ALU-G10B");
        criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-DUP", "Grupo Dup 1");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Dup 2",
                                  "codigo": "GRP-DUP",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, aluno2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveImpedirRepresentanteJaUtilizadoEmGrupoAtivo() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof J", "prof.j.grupo@unifacisa.edu.br", "PRF-G11",
                "Aluno J", "aluno.j.grupo@unifacisa.edu.br", "ALU-G11", "TUR-G11");
        criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-REP-1", "Grupo Rep 1");

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Rep 2",
                                  "codigo": "GRP-REP-2",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void devePermitirRepresentanteDeGrupoInativoEmNovoGrupo() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof K", "prof.k.grupo@unifacisa.edu.br", "PRF-G12",
                "Aluno K", "aluno.k.grupo@unifacisa.edu.br", "ALU-G12", "TUR-G12");
        Long grupoId = criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-OLD", "Grupo Antigo");
        mockMvc.perform(delete("/api/v1/grupos/" + grupoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Novo",
                                  "codigo": "GRP-NEW",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(cenario.turmaId, cenario.alunoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("GRP-NEW"))
                .andExpect(jsonPath("$.representanteId").value(cenario.alunoId))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void deveAtualizarGrupoEValidarRepresentante() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof L", "prof.l.grupo@unifacisa.edu.br", "PRF-G13",
                "Aluno L", "aluno.l.grupo@unifacisa.edu.br", "ALU-G13", "TUR-G13");
        Long aluno2 = criarAluno(token, "Aluno L2", "aluno.l2.grupo@unifacisa.edu.br", "ALU-G13B");
        Long aluno3 = criarAluno(token, "Aluno L3", "aluno.l3.grupo@unifacisa.edu.br", "ALU-G13C");
        Long grupoId = criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-UPD", "Grupo Original");

        mockMvc.perform(put("/api/v1/grupos/" + grupoId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Atualizado",
                                  "codigo": "GRP-UPD-A",
                                  "turmaId": %d,
                                  "representanteId": %d,
                                  "ativo": true
                                }
                                """.formatted(cenario.turmaId, aluno2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Grupo Atualizado"))
                .andExpect(jsonPath("$.codigo").value("GRP-UPD-A"))
                .andExpect(jsonPath("$.representanteId").value(aluno2))
                .andExpect(jsonPath("$.senha").doesNotExist());

        Long grupoOcupado = criarGrupo(token, cenario.turmaId, aluno3, "GRP-UPD-B", "Grupo Ocupado");
        mockMvc.perform(put("/api/v1/grupos/" + grupoOcupado)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Grupo Ocupado",
                                  "codigo": "GRP-UPD-B",
                                  "turmaId": %d,
                                  "representanteId": %d,
                                  "ativo": true
                                }
                                """.formatted(cenario.turmaId, aluno2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RECURSO_JA_CADASTRADO"));
    }

    @Test
    void deveConsultarListarEFiltrarGrupos() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof M", "prof.m.grupo@unifacisa.edu.br", "PRF-G14",
                "Aluno M", "aluno.m.grupo@unifacisa.edu.br", "ALU-G14", "TUR-G14");
        Long aluno2 = criarAluno(token, "Aluno M2", "aluno.m2.grupo@unifacisa.edu.br", "ALU-G14B");
        Long grupoId = criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-GET", "Grupo Consulta");
        criarGrupo(token, cenario.turmaId, aluno2, "GRP-OUTRO", "Outro Grupo");

        mockMvc.perform(get("/api/v1/grupos/" + grupoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("GRP-GET"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        mockMvc.perform(get("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").exists())
                .andExpect(jsonPath("$[0].senha").doesNotExist());

        mockMvc.perform(get("/api/v1/grupos")
                        .param("turmaId", String.valueOf(cenario.turmaId))
                        .param("representanteId", String.valueOf(cenario.alunoId))
                        .param("ativo", "true")
                        .param("busca", "Consulta")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("GRP-GET"));
    }

    @Test
    void deveInativarGrupoSemApagarTurmaNemAluno() throws Exception {
        String token = tokenAdmin();
        Cenario cenario = criarCenario(token, "Prof N", "prof.n.grupo@unifacisa.edu.br", "PRF-G15",
                "Aluno N", "aluno.n.grupo@unifacisa.edu.br", "ALU-G15", "TUR-G15");
        Long grupoId = criarGrupo(token, cenario.turmaId, cenario.alunoId, "GRP-DEL", "Grupo Inativar");

        mockMvc.perform(delete("/api/v1/grupos/" + grupoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.senha").doesNotExist());

        assertThat(grupoRepository.findById(grupoId)).isPresent();
        assertThat(grupoRepository.findById(grupoId).orElseThrow().getAtivo()).isFalse();
        assertThat(turmaRepository.findById(cenario.turmaId)).isPresent();
        assertThat(alunoRepository.findById(cenario.alunoId)).isPresent();
    }

    @Test
    void deveNegarAcessoParaProfessor() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Prof Sem Grupo", "prof.sem.grupo@unifacisa.edu.br", "PROFESSOR");
        String tokenProfessor = tokenDe("prof.sem.grupo@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/grupos")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void deveNegarAcessoParaAluno() throws Exception {
        String tokenAdmin = tokenAdmin();
        criarUsuario(tokenAdmin, "Aluno Sem Grupo", "aluno.sem.grupo@unifacisa.edu.br", "ALUNO");
        String tokenAluno = tokenDe("aluno.sem.grupo@unifacisa.edu.br");

        mockMvc.perform(get("/api/v1/grupos")
                        .header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
    }

    @Test
    void deveExigirAutenticacao() throws Exception {
        mockMvc.perform(get("/api/v1/grupos"))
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

    private Cenario criarCenario(
            String token,
            String nomeProfessor,
            String emailProfessor,
            String matriculaProfessor,
            String nomeAluno,
            String emailAluno,
            String matriculaAluno,
            String codigoTurma
    ) throws Exception {
        Long professorId = criarProfessor(token, nomeProfessor, emailProfessor, matriculaProfessor);
        Long usuarioAlunoId = criarUsuario(token, nomeAluno, emailAluno, "ALUNO");
        Long alunoId = criarAlunoParaUsuario(token, usuarioAlunoId, matriculaAluno);
        Long turmaId = criarTurma(token, professorId, codigoTurma);
        return new Cenario(professorId, usuarioAlunoId, alunoId, turmaId);
    }

    private void alterarPerfilUsuario(String token, Long usuarioId, String nome, String email, String perfil) throws Exception {
        mockMvc.perform(put("/api/v1/usuarios/" + usuarioId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "%s",
                                  "email": "%s",
                                  "perfil": "%s",
                                  "ativo": true
                                }
                                """.formatted(nome, email, perfil)))
                .andExpect(status().isOk());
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

    private Long criarAluno(String token, String nome, String email, String matricula) throws Exception {
        Long usuarioId = criarUsuario(token, nome, email, "ALUNO");
        return criarAlunoParaUsuario(token, usuarioId, matricula);
    }

    private Long criarAlunoParaUsuario(String token, Long usuarioId, String matricula) throws Exception {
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

    private Long criarTurma(String token, Long professorId, String codigo) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Turma Grupo",
                                  "codigo": "%s",
                                  "ano": 2026,
                                  "semestre": 1,
                                  "professorResponsavelId": %d
                                }
                                """.formatted(codigo, professorId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private Long criarGrupo(String token, Long turmaId, Long representanteId, String codigo, String nome) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/grupos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "%s",
                                  "codigo": "%s",
                                  "turmaId": %d,
                                  "representanteId": %d
                                }
                                """.formatted(nome, codigo, turmaId, representanteId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private record Cenario(Long professorId, Long usuarioAlunoId, Long alunoId, Long turmaId) {
    }
}
