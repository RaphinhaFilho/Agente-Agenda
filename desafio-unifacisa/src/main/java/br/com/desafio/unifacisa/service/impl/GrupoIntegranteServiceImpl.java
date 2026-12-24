package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.exception.AlunoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.IntegranteMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.AlunoTurma;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.GrupoIntegrante;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.AlunoTurmaRepository;
import br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.GrupoIntegranteService;
import br.com.desafio.unifacisa.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GrupoIntegranteServiceImpl implements GrupoIntegranteService {

    private final GrupoRepository grupoRepository;
    private final GrupoIntegranteRepository grupoIntegranteRepository;
    private final AlunoRepository alunoRepository;
    private final AlunoTurmaRepository alunoTurmaRepository;
    private final GrupoAvaliadorRepository grupoAvaliadorRepository;
    private final IntegranteMapper integranteMapper;
    private final UsuarioAtual usuarioAtual;
    private final UsuarioService usuarioService;

    @Override
    @Transactional(readOnly = true)
    public List<IntegranteResponse> listar(Long grupoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirLeitura(grupo);
        return grupoIntegranteRepository.findByGrupoIdComAluno(grupoId).stream()
                .map(item -> integranteMapper.paraResponse(item, grupo))
                .toList();
    }

    @Override
    @Transactional
    public IntegranteResponse adicionar(Long grupoId, AdicionarIntegranteRequest request) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        if (!Boolean.TRUE.equals(grupo.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido alterar integrantes de um grupo inativo.");
        }
        String matricula = request.getMatricula() == null ? "" : request.getMatricula().trim();
        if (!StringUtils.hasText(matricula)) {
            throw new RegraDeNegocioException("A matrícula é obrigatória.");
        }
        Aluno aluno = alunoRepository.findByMatricula(matricula)
                .map(existente -> alunoRepository.findByIdComUsuario(existente.getId())
                        .orElseThrow(AlunoNaoEncontradoException::new))
                .orElseGet(() -> cadastrarAluno(request, matricula, grupo.getTurma()));
        if (!Boolean.TRUE.equals(aluno.getUsuario().getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido adicionar um aluno inativo.");
        }
        garantirVinculoTurma(aluno, grupo.getTurma());
        if (grupoIntegranteRepository.existsByGrupoIdAndAlunoId(grupo.getId(), aluno.getId())) {
            throw new RecursoJaCadastradoException("Este aluno já é integrante do grupo.");
        }
        if (grupoIntegranteRepository.existsEmGrupoAtivo(aluno.getId(), grupo.getId())) {
            throw new RecursoJaCadastradoException("Este aluno já pertence a um grupo ativo.");
        }
        long atuais = grupoIntegranteRepository.countByGrupoId(grupo.getId());
        Integer maximo = grupo.getTurma().getQuantidadeMaximaIntegrantes();
        if (maximo != null && atuais >= maximo) {
            throw new RegraDeNegocioException("O grupo já atingiu a quantidade máxima de integrantes.");
        }

        GrupoIntegrante integrante = new GrupoIntegrante();
        integrante.setGrupo(grupo);
        integrante.setAluno(aluno);
        return integranteMapper.paraResponse(grupoIntegranteRepository.save(integrante), grupo);
    }

    @Override
    @Transactional
    public void remover(Long grupoId, Long alunoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        if (grupo.getRepresentante().getId().equals(alunoId)) {
            throw new RegraDeNegocioException("Não é permitido remover o representante do grupo.");
        }
        GrupoIntegrante integrante = grupoIntegranteRepository.findByGrupoIdAndAlunoId(grupoId, alunoId)
                .orElseThrow(() -> new RegraDeNegocioException("O aluno não é integrante deste grupo."));
        grupoIntegranteRepository.delete(integrante);
    }

    private Aluno cadastrarAluno(AdicionarIntegranteRequest request, String matricula, Turma turma) {
        if (!StringUtils.hasText(request.getNome())) {
            throw new RegraDeNegocioException(
                    "Aluno não encontrado. Informe o nome para cadastrá-lo no grupo. Integrantes não recebem senha de acesso."
            );
        }
        Usuario usuario = usuarioService.criarSemAcesso(
                request.getNome().trim(),
                emailDoIntegrante(request.getEmail(), matricula),
                PerfilUsuario.ALUNO
        );
        Aluno aluno = new Aluno();
        aluno.setUsuario(usuario);
        aluno.setMatricula(matricula);
        String curso = StringUtils.hasText(request.getCurso())
                ? request.getCurso().trim()
                : (StringUtils.hasText(turma.getCurso()) ? turma.getCurso() : "ADS");
        aluno.setCurso(curso);
        aluno.setPeriodo(request.getPeriodo() != null ? request.getPeriodo() : turma.getPeriodo());
        aluno.setRepresentante(Boolean.FALSE);
        return alunoRepository.save(aluno);
    }

    private String emailDoIntegrante(String emailInformado, String matricula) {
        if (StringUtils.hasText(emailInformado)) {
            return emailInformado;
        }
        String local = matricula.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]+", "");
        if (!StringUtils.hasText(local)) {
            local = "aluno";
        }
        return local + "@integrante.unifacisa.local";
    }

    private void garantirVinculoTurma(Aluno aluno, Turma turma) {
        if (!alunoTurmaRepository.existsByAlunoIdAndTurmaId(aluno.getId(), turma.getId())) {
            AlunoTurma vinculo = new AlunoTurma();
            vinculo.setAluno(aluno);
            vinculo.setTurma(turma);
            alunoTurmaRepository.save(vinculo);
        }
    }

    private Grupo buscarGrupo(Long grupoId) {
        return grupoRepository.findByIdComRelacionamentos(grupoId).orElseThrow(GrupoNaoEncontradoException::new);
    }

    private void garantirLeitura(Grupo grupo) {
        var principal = usuarioAtual.principal();
        if (principal.getPerfil() == PerfilUsuario.ADMIN) {
            return;
        }
        if (principal.getPerfil() == PerfilUsuario.PROFESSOR) {
            var professor = usuarioAtual.professor();
            if (grupoAvaliadorRepository.existsByGrupoIdAndProfessorId(grupo.getId(), professor.getId())
                    || grupo.getTurma().getProfessorResponsavel().getId().equals(professor.getId())) {
                return;
            }
        }
        if (principal.getPerfil() == PerfilUsuario.ALUNO) {
            Aluno aluno = usuarioAtual.aluno();
            if (grupoIntegranteRepository.existsByGrupoIdAndAlunoId(grupo.getId(), aluno.getId())) {
                return;
            }
        }
        throw new AccessDeniedException("Acesso negado.");
    }

    private void garantirEdicao(Grupo grupo) {
        var principal = usuarioAtual.principal();
        if (principal.getPerfil() == PerfilUsuario.ADMIN) {
            return;
        }
        if (principal.getPerfil() == PerfilUsuario.ALUNO) {
            Aluno aluno = usuarioAtual.aluno();
            if (grupo.getRepresentante().getId().equals(aluno.getId())) {
                return;
            }
        }
        throw new AccessDeniedException("Acesso negado.");
    }
}
