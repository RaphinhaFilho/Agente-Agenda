package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.CriarGrupoRequest;
import br.com.desafio.unifacisa.dto.response.GrupoResponse;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.GrupoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.AlunoTurmaRepository;
import br.com.desafio.unifacisa.repository.AvaliacaoRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
import br.com.desafio.unifacisa.repository.ProjetoRepository;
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
class GrupoServiceImplTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private TurmaRepository turmaRepository;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private AlunoTurmaRepository alunoTurmaRepository;

    @Mock
    private GrupoIntegranteRepository grupoIntegranteRepository;

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private AvaliacaoRepository avaliacaoRepository;

    @Mock
    private br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository grupoAvaliadorRepository;

    @Mock
    private br.com.desafio.unifacisa.security.UsuarioAtual usuarioAtual;

    private GrupoServiceImpl grupoService;

    @BeforeEach
    void setUp() {
        grupoService = new GrupoServiceImpl(
                grupoRepository,
                turmaRepository,
                alunoRepository,
                alunoTurmaRepository,
                grupoIntegranteRepository,
                projetoRepository,
                avaliacaoRepository,
                grupoAvaliadorRepository,
                new GrupoMapper(),
                usuarioAtual
        );
    }

    @Test
    void deveCriarGrupoComDadosValidos() {
        when(turmaRepository.findByIdComProfessor(1L)).thenReturn(Optional.of(turmaAtiva()));
        when(alunoRepository.findByIdComUsuario(2L)).thenReturn(Optional.of(aluno(2L, PerfilUsuario.ALUNO, true)));
        when(grupoRepository.existsByCodigo("GRP-001")).thenReturn(false);
        when(grupoRepository.existsByRepresentanteIdAndAtivoTrue(2L)).thenReturn(false);
        when(grupoIntegranteRepository.existsEmGrupoAtivo(2L, null)).thenReturn(false);
        when(alunoTurmaRepository.existsByAlunoIdAndTurmaId(2L, 1L)).thenReturn(false);
        when(grupoRepository.save(any(Grupo.class))).thenAnswer(invocation -> {
            Grupo grupo = invocation.getArgument(0);
            grupo.setId(10L);
            return grupo;
        });
        when(grupoIntegranteRepository.existsByGrupoIdAndAlunoId(10L, 2L)).thenReturn(false);
        when(grupoIntegranteRepository.countByGrupoId(10L)).thenReturn(1L);
        when(projetoRepository.existsByGrupoId(10L)).thenReturn(false);
        when(avaliacaoRepository.findByGrupoIdComProfessor(10L)).thenReturn(java.util.List.of());

        CriarGrupoRequest request = new CriarGrupoRequest();
        request.setNome(" Grupo Alpha ");
        request.setCodigo(" GRP-001 ");
        request.setTurmaId(1L);
        request.setRepresentanteId(2L);

        GrupoResponse response = grupoService.cadastrar(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getNome()).isEqualTo("Grupo Alpha");
        assertThat(response.getCodigo()).isEqualTo("GRP-001");
        assertThat(response.getAtivo()).isTrue();
        assertThat(response.getRepresentanteMatricula()).isEqualTo("ALU-001");
    }

    @Test
    void deveImpedirTurmaInativa() {
        Turma turma = turmaAtiva();
        turma.setAtiva(false);
        when(grupoRepository.existsByCodigo("GRP-002")).thenReturn(false);
        when(turmaRepository.findByIdComProfessor(1L)).thenReturn(Optional.of(turma));

        CriarGrupoRequest request = new CriarGrupoRequest();
        request.setNome("Grupo");
        request.setCodigo("GRP-002");
        request.setTurmaId(1L);
        request.setRepresentanteId(2L);

        assertThatThrownBy(() -> grupoService.cadastrar(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("Não é permitido vincular o grupo a uma turma inativa.");
        verify(grupoRepository, never()).save(any());
    }

    @Test
    void deveImpedirRepresentanteDeGrupoAtivo() {
        when(turmaRepository.findByIdComProfessor(1L)).thenReturn(Optional.of(turmaAtiva()));
        when(alunoRepository.findByIdComUsuario(2L)).thenReturn(Optional.of(aluno(2L, PerfilUsuario.ALUNO, true)));
        when(grupoRepository.existsByCodigo("GRP-003")).thenReturn(false);
        when(grupoRepository.existsByRepresentanteIdAndAtivoTrue(2L)).thenReturn(true);

        CriarGrupoRequest request = new CriarGrupoRequest();
        request.setNome("Grupo");
        request.setCodigo("GRP-003");
        request.setTurmaId(1L);
        request.setRepresentanteId(2L);

        assertThatThrownBy(() -> grupoService.cadastrar(request))
                .isInstanceOf(RecursoJaCadastradoException.class)
                .hasMessage("Este aluno já é representante de um grupo ativo.");
    }

    @Test
    void devePermitirRepresentanteAposInativar() {
        Grupo grupo = new Grupo();
        grupo.setId(8L);
        grupo.setNome("Grupo");
        grupo.setCodigo("GRP-004");
        grupo.setAtivo(true);
        grupo.setTurma(turmaAtiva());
        grupo.setRepresentante(aluno(2L, PerfilUsuario.ALUNO, true));
        when(grupoRepository.findByIdComRelacionamentos(8L)).thenReturn(Optional.of(grupo));
        when(grupoRepository.save(any(Grupo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(grupoIntegranteRepository.countByGrupoId(8L)).thenReturn(1L);
        when(projetoRepository.existsByGrupoId(8L)).thenReturn(false);
        when(avaliacaoRepository.findByGrupoIdComProfessor(8L)).thenReturn(java.util.List.of());

        GrupoResponse response = grupoService.inativar(8L);

        assertThat(response.getAtivo()).isFalse();
        verify(grupoRepository, never()).delete(any());
    }

    private Turma turmaAtiva() {
        Turma turma = new Turma();
        turma.setId(1L);
        turma.setNome("Turma Grupo");
        turma.setCodigo("TUR-001");
        turma.setAtiva(true);
        turma.setQuantidadeMinimaIntegrantes(2);
        turma.setQuantidadeMaximaIntegrantes(5);
        return turma;
    }

    private Aluno aluno(Long id, PerfilUsuario perfil, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(20L);
        usuario.setNome("João");
        usuario.setEmail("joao@unifacisa.edu.br");
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);

        Aluno aluno = new Aluno();
        aluno.setId(id);
        aluno.setMatricula("ALU-001");
        aluno.setUsuario(usuario);
        return aluno;
    }
}
