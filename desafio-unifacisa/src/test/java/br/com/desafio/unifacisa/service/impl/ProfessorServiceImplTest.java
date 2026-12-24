package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarProfessorRequest;
import br.com.desafio.unifacisa.dto.request.CriarProfessorRequest;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.ProfessorMapper;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceImplTest {

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ProfessorServiceImpl professorService;

    @BeforeEach
    void setUp() {
        professorService = new ProfessorServiceImpl(professorRepository, usuarioRepository, new ProfessorMapper());
    }

    @Test
    void deveCriarProfessorComUsuarioProfessor() {
        Usuario usuario = usuario(10L, PerfilUsuario.PROFESSOR, true);
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(professorRepository.existsByUsuarioId(10L)).thenReturn(false);
        when(professorRepository.existsByMatricula("PRF-001")).thenReturn(false);
        when(professorRepository.save(any(Professor.class))).thenAnswer(invocation -> {
            Professor professor = invocation.getArgument(0);
            professor.setId(1L);
            return professor;
        });

        CriarProfessorRequest request = new CriarProfessorRequest();
        request.setUsuarioId(10L);
        request.setMatricula(" PRF-001 ");
        request.setCurso(" ADS ");

        ProfessorResponse response = professorService.cadastrar(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsuarioId()).isEqualTo(10L);
        assertThat(response.getMatricula()).isEqualTo("PRF-001");
        assertThat(response.getCurso()).isEqualTo("ADS");
        assertThat(response.getNome()).isEqualTo("Professor");
        assertThat(response.getEmail()).isEqualTo("professor@unifacisa.edu.br");
    }

    @Test
    void deveImpedirProfessorComUsuarioAluno() {
        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(usuario(11L, PerfilUsuario.ALUNO, true)));

        CriarProfessorRequest request = new CriarProfessorRequest();
        request.setUsuarioId(11L);
        request.setMatricula("PRF-002");

        assertThatThrownBy(() -> professorService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("O usuário informado não possui perfil PROFESSOR.");
        verify(professorRepository, never()).save(any());
    }

    @Test
    void deveImpedirProfessorComUsuarioAdmin() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(1L, PerfilUsuario.ADMIN, true)));

        CriarProfessorRequest request = new CriarProfessorRequest();
        request.setUsuarioId(1L);
        request.setMatricula("PRF-003");

        assertThatThrownBy(() -> professorService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("O usuário informado não possui perfil PROFESSOR.");
    }

    @Test
    void deveImpedirUsuarioInativo() {
        when(usuarioRepository.findById(12L)).thenReturn(Optional.of(usuario(12L, PerfilUsuario.PROFESSOR, false)));

        CriarProfessorRequest request = new CriarProfessorRequest();
        request.setUsuarioId(12L);
        request.setMatricula("PRF-004");

        assertThatThrownBy(() -> professorService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("Não é permitido vincular um usuário inativo.");
    }

    @Test
    void deveImpedirProfessorDuplicado() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario(10L, PerfilUsuario.PROFESSOR, true)));
        when(professorRepository.existsByUsuarioId(10L)).thenReturn(true);

        CriarProfessorRequest request = new CriarProfessorRequest();
        request.setUsuarioId(10L);
        request.setMatricula("PRF-005");

        assertThatThrownBy(() -> professorService.cadastrar(request))
                .isInstanceOf(RecursoJaCadastradoException.class)
                .hasMessage("Este usuário já está vinculado a um professor.");
    }

    @Test
    void deveImpedirMatriculaDuplicadaNaAtualizacao() {
        Professor professor = new Professor();
        professor.setId(2L);
        professor.setUsuario(usuario(10L, PerfilUsuario.PROFESSOR, true));
        when(professorRepository.findByIdComUsuario(2L)).thenReturn(Optional.of(professor));
        when(professorRepository.existsByMatriculaAndIdNot("PRF-001", 2L)).thenReturn(true);

        AtualizarProfessorRequest request = new AtualizarProfessorRequest();
        request.setMatricula("PRF-001");

        assertThatThrownBy(() -> professorService.atualizar(2L, request))
                .isInstanceOf(RecursoJaCadastradoException.class)
                .hasMessage("Matrícula já cadastrada.");
    }

    private Usuario usuario(Long id, PerfilUsuario perfil, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Professor");
        usuario.setEmail("professor@unifacisa.edu.br");
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        return usuario;
    }
}
