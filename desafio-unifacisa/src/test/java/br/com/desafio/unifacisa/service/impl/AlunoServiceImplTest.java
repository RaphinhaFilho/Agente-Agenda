package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.CriarAlunoRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.AlunoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.security.UsuarioAutenticado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlunoServiceImplTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private AlunoServiceImpl alunoService;

    @BeforeEach
    void setUp() {
        alunoService = new AlunoServiceImpl(alunoRepository, usuarioRepository, new AlunoMapper());
        autenticar(admin());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveCriarAlunoComUsuarioAluno() {
        Usuario usuario = usuario(20L, PerfilUsuario.ALUNO, true);
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(usuario));
        when(alunoRepository.existsByUsuarioId(20L)).thenReturn(false);
        when(alunoRepository.existsByMatricula("ALU-001")).thenReturn(false);
        when(alunoRepository.save(any(Aluno.class))).thenAnswer(invocation -> {
            Aluno aluno = invocation.getArgument(0);
            aluno.setId(1L);
            return aluno;
        });

        CriarAlunoRequest request = new CriarAlunoRequest();
        request.setUsuarioId(20L);
        request.setMatricula("ALU-001");
        request.setCurso("ADS");
        request.setPeriodo(2);
        request.setRepresentante(true);

        AlunoResponse response = alunoService.cadastrar(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsuarioId()).isEqualTo(20L);
        assertThat(response.getMatricula()).isEqualTo("ALU-001");
        assertThat(response.getRepresentante()).isTrue();
        assertThat(response.getPeriodo()).isEqualTo(2);
    }

    @Test
    void deveImpedirAlunoComUsuarioProfessor() {
        when(usuarioRepository.findById(21L)).thenReturn(Optional.of(usuario(21L, PerfilUsuario.PROFESSOR, true)));

        CriarAlunoRequest request = new CriarAlunoRequest();
        request.setUsuarioId(21L);
        request.setMatricula("ALU-002");
        request.setCurso("ADS");

        assertThatThrownBy(() -> alunoService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("O usuário informado não possui perfil ALUNO.");
    }

    @Test
    void deveImpedirAlunoDuplicado() {
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(usuario(20L, PerfilUsuario.ALUNO, true)));
        when(alunoRepository.existsByUsuarioId(20L)).thenReturn(true);

        CriarAlunoRequest request = new CriarAlunoRequest();
        request.setUsuarioId(20L);
        request.setMatricula("ALU-003");
        request.setCurso("ADS");

        assertThatThrownBy(() -> alunoService.cadastrar(request))
                .isInstanceOf(RecursoJaCadastradoException.class)
                .hasMessage("Este usuário já está vinculado a um aluno.");
    }

    @Test
    void alunoNaoConsultaCadastroDeOutroAluno() {
        Aluno aluno = new Aluno();
        aluno.setId(9L);
        aluno.setUsuario(usuario(30L, PerfilUsuario.ALUNO, true));
        when(alunoRepository.findByIdComUsuario(9L)).thenReturn(Optional.of(aluno));
        autenticar(new UsuarioAutenticado(31L, "Outro", "outro@unifacisa.edu.br", "x", PerfilUsuario.ALUNO, true));

        assertThatThrownBy(() -> alunoService.buscarPorId(9L))
                .isInstanceOf(AccessDeniedException.class);
    }

    private void autenticar(UsuarioAutenticado autenticado) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(autenticado, null, autenticado.getAuthorities())
        );
    }

    private UsuarioAutenticado admin() {
        return new UsuarioAutenticado(1L, "Admin", "admin@unifacisa.edu.br", "x", PerfilUsuario.ADMIN, true);
    }

    private Usuario usuario(Long id, PerfilUsuario perfil, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Aluno");
        usuario.setEmail("aluno@unifacisa.edu.br");
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        return usuario;
    }
}
