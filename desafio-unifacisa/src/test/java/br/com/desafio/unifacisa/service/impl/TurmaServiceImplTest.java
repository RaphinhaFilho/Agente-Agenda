package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarTurmaRequest;
import br.com.desafio.unifacisa.dto.request.CriarTurmaRequest;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.exception.ProfessorNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.TurmaMapper;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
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
class TurmaServiceImplTest {

    @Mock
    private TurmaRepository turmaRepository;

    @Mock
    private ProfessorRepository professorRepository;

    private TurmaServiceImpl turmaService;

    @BeforeEach
    void setUp() {
        turmaService = new TurmaServiceImpl(turmaRepository, professorRepository, new TurmaMapper());
    }

    @Test
    void deveCriarTurmaComProfessorValido() {
        Professor professor = professor(7L, PerfilUsuario.PROFESSOR, true);
        when(professorRepository.findByIdComUsuario(7L)).thenReturn(Optional.of(professor));
        when(turmaRepository.existsByCodigo("TUR-001")).thenReturn(false);
        when(turmaRepository.save(any(Turma.class))).thenAnswer(invocation -> {
            Turma turma = invocation.getArgument(0);
            turma.setId(1L);
            return turma;
        });

        CriarTurmaRequest request = new CriarTurmaRequest();
        request.setNome(" Projeto Integrador ");
        request.setCodigo(" TUR-001 ");
        request.setAno(2026);
        request.setSemestre(1);
        request.setProfessorResponsavelId(7L);

        TurmaResponse response = turmaService.cadastrar(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNome()).isEqualTo("Projeto Integrador");
        assertThat(response.getCodigo()).isEqualTo("TUR-001");
        assertThat(response.getAtiva()).isTrue();
        assertThat(response.getProfessorResponsavelId()).isEqualTo(7L);
        assertThat(response.getProfessorNome()).isEqualTo("Professor");
    }

    @Test
    void deveImpedirProfessorInexistente() {
        when(professorRepository.findByIdComUsuario(99L)).thenReturn(Optional.empty());

        CriarTurmaRequest request = new CriarTurmaRequest();
        request.setNome("Turma");
        request.setCodigo("TUR-002");
        request.setAno(2026);
        request.setSemestre(1);
        request.setProfessorResponsavelId(99L);

        assertThatThrownBy(() -> turmaService.cadastrar(request))
                .isInstanceOf(ProfessorNaoEncontradoException.class);
        verify(turmaRepository, never()).save(any());
    }

    @Test
    void deveImpedirUsuarioInativo() {
        when(professorRepository.findByIdComUsuario(7L))
                .thenReturn(Optional.of(professor(7L, PerfilUsuario.PROFESSOR, false)));

        CriarTurmaRequest request = new CriarTurmaRequest();
        request.setNome("Turma");
        request.setCodigo("TUR-003");
        request.setAno(2026);
        request.setSemestre(1);
        request.setProfessorResponsavelId(7L);

        assertThatThrownBy(() -> turmaService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("Não é permitido vincular um professor inativo.");
    }

    @Test
    void deveImpedirCodigoDuplicadoNaAtualizacao() {
        Turma turma = new Turma();
        turma.setId(2L);
        turma.setProfessorResponsavel(professor(7L, PerfilUsuario.PROFESSOR, true));
        when(turmaRepository.findByIdComProfessor(2L)).thenReturn(Optional.of(turma));
        when(turmaRepository.existsByCodigoAndIdNot("TUR-001", 2L)).thenReturn(true);

        AtualizarTurmaRequest request = new AtualizarTurmaRequest();
        request.setNome("Turma");
        request.setCodigo("TUR-001");
        request.setAno(2026);
        request.setSemestre(1);
        request.setProfessorResponsavelId(7L);
        request.setAtiva(true);

        assertThatThrownBy(() -> turmaService.atualizar(2L, request))
                .isInstanceOf(RecursoJaCadastradoException.class)
                .hasMessage("Código já cadastrado.");
    }

    @Test
    void deveInativarSemRemoverRegistro() {
        Turma turma = new Turma();
        turma.setId(3L);
        turma.setNome("Turma");
        turma.setCodigo("TUR-004");
        turma.setAno(2026);
        turma.setSemestre(1);
        turma.setAtiva(true);
        turma.setProfessorResponsavel(professor(7L, PerfilUsuario.PROFESSOR, true));
        when(turmaRepository.findByIdComProfessor(3L)).thenReturn(Optional.of(turma));
        when(turmaRepository.save(any(Turma.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TurmaResponse response = turmaService.inativar(3L);

        assertThat(response.getAtiva()).isFalse();
        verify(turmaRepository).save(turma);
        verify(turmaRepository, never()).delete(any());
    }

    private Professor professor(Long id, PerfilUsuario perfil, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(10L);
        usuario.setNome("Professor");
        usuario.setEmail("professor@unifacisa.edu.br");
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);

        Professor professor = new Professor();
        professor.setId(id);
        professor.setUsuario(usuario);
        return professor;
    }
}
