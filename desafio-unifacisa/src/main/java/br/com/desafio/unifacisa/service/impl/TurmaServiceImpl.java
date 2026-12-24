package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarTurmaRequest;
import br.com.desafio.unifacisa.dto.request.CriarTurmaRequest;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.exception.ProfessorNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.TurmaNaoEncontradaException;
import br.com.desafio.unifacisa.mapper.TurmaMapper;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
import br.com.desafio.unifacisa.service.TurmaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TurmaServiceImpl implements TurmaService {

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;
    private final TurmaMapper turmaMapper;

    @Override
    @Transactional
    public TurmaResponse cadastrar(CriarTurmaRequest request) {
        String codigo = normalizarCodigo(request.getCodigo());
        validarCodigoUnico(codigo, null);
        validarAno(request.getAno());
        validarSemestre(request.getSemestre());
        validarPeriodo(request.getPeriodo());

        Professor professor = buscarProfessorValido(request.getProfessorResponsavelId());

        Turma turma = new Turma();
        turma.setNome(normalizarNome(request.getNome()));
        turma.setCodigo(codigo);
        turma.setCurso(normalizarCurso(request.getCurso()));
        turma.setPeriodo(request.getPeriodo());
        turma.setAno(request.getAno());
        turma.setSemestre(request.getSemestre());
        turma.setProfessorResponsavel(professor);
        aplicarQuantidades(turma, request.getQuantidadeMinimaIntegrantes(), request.getQuantidadeMaximaIntegrantes(), true);
        turma.setAtiva(request.getAtiva() == null ? Boolean.TRUE : request.getAtiva());
        return turmaMapper.paraResponse(turmaRepository.save(turma));
    }

    @Override
    @Transactional(readOnly = true)
    public TurmaResponse buscarPorId(Long id) {
        return turmaMapper.paraResponse(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurmaResponse> listar(
            Long professorResponsavelId,
            Integer ano,
            Integer semestre,
            Boolean ativa,
            String busca
    ) {
        String termo = StringUtils.hasText(busca) ? "%" + busca.trim().toLowerCase(java.util.Locale.ROOT) + "%" : null;
        return turmaRepository.buscar(professorResponsavelId, ano, semestre, ativa, termo).stream()
                .map(turmaMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public TurmaResponse atualizar(Long id, AtualizarTurmaRequest request) {
        Turma turma = buscarOuFalhar(id);
        String codigo = normalizarCodigo(request.getCodigo());
        validarCodigoUnico(codigo, id);
        validarAno(request.getAno());
        validarSemestre(request.getSemestre());
        validarPeriodo(request.getPeriodo());

        Professor professor = buscarProfessorValido(request.getProfessorResponsavelId());

        turma.setNome(normalizarNome(request.getNome()));
        turma.setCodigo(codigo);
        turma.setCurso(normalizarCurso(request.getCurso()));
        turma.setPeriodo(request.getPeriodo());
        turma.setAno(request.getAno());
        turma.setSemestre(request.getSemestre());
        turma.setProfessorResponsavel(professor);
        aplicarQuantidades(turma, request.getQuantidadeMinimaIntegrantes(), request.getQuantidadeMaximaIntegrantes(), false);
        turma.setAtiva(request.getAtiva());
        return turmaMapper.paraResponse(turmaRepository.save(turma));
    }

    @Override
    @Transactional
    public TurmaResponse inativar(Long id) {
        Turma turma = buscarOuFalhar(id);
        turma.setAtiva(Boolean.FALSE);
        return turmaMapper.paraResponse(turmaRepository.save(turma));
    }

    private Turma buscarOuFalhar(Long id) {
        return turmaRepository.findByIdComProfessor(id).orElseThrow(TurmaNaoEncontradaException::new);
    }

    private Professor buscarProfessorValido(Long professorId) {
        if (professorId == null) {
            throw new RegraDeNegocioException("O professor responsável é obrigatório.");
        }
        Professor professor = professorRepository.findByIdComUsuario(professorId)
                .orElseThrow(ProfessorNaoEncontradoException::new);
        Usuario usuario = professor.getUsuario();
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido vincular um professor inativo.");
        }
        if (usuario.getPerfil() != PerfilUsuario.PROFESSOR) {
            throw new RegraDeNegocioException("O usuário informado não possui perfil PROFESSOR.");
        }
        return professor;
    }

    private void validarCodigoUnico(String codigo, Long idAtual) {
        boolean duplicado = idAtual == null
                ? turmaRepository.existsByCodigo(codigo)
                : turmaRepository.existsByCodigoAndIdNot(codigo, idAtual);
        if (duplicado) {
            throw new RecursoJaCadastradoException("Código já cadastrado.");
        }
    }

    private String normalizarNome(String nome) {
        if (!StringUtils.hasText(nome)) {
            throw new RegraDeNegocioException("O nome é obrigatório.");
        }
        return nome.trim();
    }

    private String normalizarCodigo(String codigo) {
        if (!StringUtils.hasText(codigo)) {
            throw new RegraDeNegocioException("O código é obrigatório.");
        }
        return codigo.trim();
    }

    private String normalizarCurso(String curso) {
        return StringUtils.hasText(curso) ? curso.trim() : null;
    }

    private void validarAno(Integer ano) {
        if (ano == null || ano < 2000 || ano > 2100) {
            throw new RegraDeNegocioException("O ano deve estar entre 2000 e 2100.");
        }
    }

    private void validarSemestre(Integer semestre) {
        if (semestre == null || (semestre != 1 && semestre != 2)) {
            throw new RegraDeNegocioException("O semestre deve ser 1 ou 2.");
        }
    }

    private void validarPeriodo(Integer periodo) {
        if (periodo != null && (periodo < 1 || periodo > 20)) {
            throw new RegraDeNegocioException("O período deve estar entre 1 e 20.");
        }
    }

    private void aplicarQuantidades(Turma turma, Integer minima, Integer maxima, boolean criacao) {
        int min = minima != null ? minima : (criacao || turma.getQuantidadeMinimaIntegrantes() == null
                ? 2
                : turma.getQuantidadeMinimaIntegrantes());
        int max = maxima != null ? maxima : (criacao || turma.getQuantidadeMaximaIntegrantes() == null
                ? 5
                : turma.getQuantidadeMaximaIntegrantes());
        if (min < 1 || max < 1) {
            throw new RegraDeNegocioException("As quantidades de integrantes devem ser positivas.");
        }
        if (min > max) {
            throw new RegraDeNegocioException("A quantidade mínima deve ser menor ou igual à máxima.");
        }
        turma.setQuantidadeMinimaIntegrantes(min);
        turma.setQuantidadeMaximaIntegrantes(max);
    }
}
