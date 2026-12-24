package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtribuirAvaliadorRequest;
import br.com.desafio.unifacisa.dto.request.SalvarAvaliacaoRequest;
import br.com.desafio.unifacisa.dto.response.AvaliacaoResponse;
import br.com.desafio.unifacisa.dto.response.AvaliadorResponse;
import br.com.desafio.unifacisa.exception.AvaliacaoNaoEncontradaException;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.ProfessorNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.AvaliacaoMapper;
import br.com.desafio.unifacisa.mapper.AvaliadorMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Avaliacao;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.GrupoAvaliador;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AvaliacaoRepository;
import br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.AvaliacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvaliacaoServiceImpl implements AvaliacaoService {

    private static final int MAXIMO_AVALIADORES = 3;

    private final GrupoRepository grupoRepository;
    private final ProfessorRepository professorRepository;
    private final GrupoAvaliadorRepository grupoAvaliadorRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final GrupoIntegranteRepository grupoIntegranteRepository;
    private final AvaliadorMapper avaliadorMapper;
    private final AvaliacaoMapper avaliacaoMapper;
    private final UsuarioAtual usuarioAtual;

    @Override
    @Transactional(readOnly = true)
    public List<AvaliadorResponse> listarAvaliadores(Long grupoId) {
        buscarGrupo(grupoId);
        return grupoAvaliadorRepository.findByGrupoIdComProfessor(grupoId).stream()
                .map(avaliadorMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public AvaliadorResponse atribuir(Long grupoId, AtribuirAvaliadorRequest request) {
        Grupo grupo = buscarGrupo(grupoId);
        Professor professor = professorRepository.findByIdComUsuario(request.getProfessorId())
                .orElseThrow(ProfessorNaoEncontradoException::new);
        if (!Boolean.TRUE.equals(professor.getUsuario().getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido atribuir um professor inativo.");
        }
        if (grupoAvaliadorRepository.existsByGrupoIdAndProfessorId(grupo.getId(), professor.getId())) {
            throw new RecursoJaCadastradoException("Este professor já é avaliador do grupo.");
        }
        if (grupoAvaliadorRepository.countByGrupoId(grupo.getId()) >= MAXIMO_AVALIADORES) {
            throw new RegraDeNegocioException("O grupo já possui o máximo de 3 avaliadores.");
        }
        GrupoAvaliador vinculo = new GrupoAvaliador();
        vinculo.setGrupo(grupo);
        vinculo.setProfessor(professor);
        return avaliadorMapper.paraResponse(grupoAvaliadorRepository.save(vinculo));
    }

    @Override
    @Transactional
    public void removerAvaliador(Long grupoId, Long professorId) {
        buscarGrupo(grupoId);
        GrupoAvaliador vinculo = grupoAvaliadorRepository.findByGrupoIdAndProfessorId(grupoId, professorId)
                .orElseThrow(() -> new RegraDeNegocioException("O professor não é avaliador deste grupo."));
        grupoAvaliadorRepository.delete(vinculo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvaliacaoResponse> listar(Long grupoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirLeitura(grupo);
        return avaliacaoRepository.findByGrupoIdComProfessor(grupoId).stream()
                .map(avaliacaoMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public AvaliacaoResponse criar(Long grupoId, SalvarAvaliacaoRequest request) {
        Grupo grupo = buscarGrupo(grupoId);
        Professor professor = usuarioAtual.professor();
        if (!grupoAvaliadorRepository.existsByGrupoIdAndProfessorId(grupo.getId(), professor.getId())) {
            throw new AccessDeniedException("Acesso negado.");
        }
        if (avaliacaoRepository.existsByGrupoIdAndProfessorId(grupo.getId(), professor.getId())) {
            throw new RecursoJaCadastradoException("Você já avaliou este grupo.");
        }
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setGrupo(grupo);
        avaliacao.setProfessor(professor);
        preencher(avaliacao, request);
        Avaliacao salva = avaliacaoRepository.save(avaliacao);
        professor = professorRepository.findByIdComUsuario(professor.getId()).orElse(professor);
        salva.setProfessor(professor);
        salva.setGrupo(grupo);
        return avaliacaoMapper.paraResponse(salva);
    }

    @Override
    @Transactional
    public AvaliacaoResponse atualizar(Long avaliacaoId, SalvarAvaliacaoRequest request) {
        Avaliacao avaliacao = avaliacaoRepository.findByIdComRelacionamentos(avaliacaoId)
                .orElseThrow(AvaliacaoNaoEncontradaException::new);
        Professor professor = usuarioAtual.professor();
        if (!avaliacao.getProfessor().getId().equals(professor.getId())) {
            throw new AccessDeniedException("Acesso negado.");
        }
        preencher(avaliacao, request);
        return avaliacaoMapper.paraResponse(avaliacaoRepository.save(avaliacao));
    }

    private void preencher(Avaliacao avaliacao, SalvarAvaliacaoRequest request) {
        BigDecimal nota = request.getNota();
        if (nota == null || nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(BigDecimal.TEN) > 0) {
            throw new RegraDeNegocioException("A nota deve estar entre 0 e 10.");
        }
        avaliacao.setNota(nota);
        avaliacao.setComentario(StringUtils.hasText(request.getComentario()) ? request.getComentario().trim() : null);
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
}
