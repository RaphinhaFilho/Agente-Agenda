package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.response.ProfessorGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.mapper.ProfessorMapper;
import br.com.desafio.unifacisa.mapper.TurmaMapper;
import br.com.desafio.unifacisa.model.entity.Avaliacao;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.repository.AvaliacaoRepository;
import br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository;
import br.com.desafio.unifacisa.repository.ProjetoRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.ProfessorPainelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfessorPainelServiceImpl implements ProfessorPainelService {

    private final UsuarioAtual usuarioAtual;
    private final TurmaRepository turmaRepository;
    private final GrupoAvaliadorRepository grupoAvaliadorRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final ProjetoRepository projetoRepository;
    private final ProfessorMapper professorMapper;
    private final TurmaMapper turmaMapper;

    @Override
    @Transactional(readOnly = true)
    public ProfessorResponse me() {
        return professorMapper.paraResponse(usuarioAtual.professor());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurmaResponse> turmas() {
        Professor professor = usuarioAtual.professor();
        return turmaRepository.findByProfessorResponsavelId(professor.getId()).stream()
                .map(turmaMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfessorGrupoResponse> grupos() {
        Professor professor = usuarioAtual.professor();
        Map<Long, ProfessorGrupoResponse> grupos = new LinkedHashMap<>();
        grupoAvaliadorRepository.findByProfessorIdComGrupo(professor.getId()).forEach(vinculo -> {
            Grupo grupo = vinculo.getGrupo();
            grupos.put(grupo.getId(), montar(grupo, professor.getId()));
        });
        return List.copyOf(grupos.values());
    }

    private ProfessorGrupoResponse montar(Grupo grupo, Long professorId) {
        ProfessorGrupoResponse response = new ProfessorGrupoResponse();
        response.setId(grupo.getId());
        response.setNome(grupo.getNome());
        response.setCodigo(grupo.getCodigo());
        response.setTurmaId(grupo.getTurma().getId());
        response.setTurmaNome(grupo.getTurma().getNome());
        response.setRepresentanteNome(grupo.getRepresentante().getUsuario().getNome());
        response.setAtivo(grupo.getAtivo());
        response.setTemProjeto(projetoRepository.existsByGrupoId(grupo.getId()));
        var avaliacoes = avaliacaoRepository.findByGrupoIdComProfessor(grupo.getId());
        avaliacoes.stream()
                .filter(item -> item.getProfessor().getId().equals(professorId))
                .findFirst()
                .ifPresent(minha -> {
                    response.setAvaliadoPorMim(true);
                    response.setMinhaNota(minha.getNota());
                });
        if (response.getAvaliadoPorMim() == null) {
            response.setAvaliadoPorMim(false);
        }
        if (!avaliacoes.isEmpty()) {
            BigDecimal soma = avaliacoes.stream().map(Avaliacao::getNota).reduce(BigDecimal.ZERO, BigDecimal::add);
            response.setNotaFinal(soma.divide(BigDecimal.valueOf(avaliacoes.size()), 2, RoundingMode.HALF_UP));
        }
        return response;
    }
}
