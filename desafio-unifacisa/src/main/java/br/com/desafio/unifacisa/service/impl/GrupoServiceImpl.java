package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarGrupoRequest;
import br.com.desafio.unifacisa.dto.request.CriarGrupoRequest;
import br.com.desafio.unifacisa.dto.response.GrupoResponse;
import br.com.desafio.unifacisa.exception.AlunoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.TurmaNaoEncontradaException;
import br.com.desafio.unifacisa.mapper.GrupoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.AlunoTurma;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.GrupoIntegrante;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.AlunoTurmaRepository;
import br.com.desafio.unifacisa.repository.AvaliacaoRepository;
import br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
import br.com.desafio.unifacisa.repository.ProjetoRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.GrupoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GrupoServiceImpl implements GrupoService {

    private final GrupoRepository grupoRepository;
    private final TurmaRepository turmaRepository;
    private final AlunoRepository alunoRepository;
    private final AlunoTurmaRepository alunoTurmaRepository;
    private final GrupoIntegranteRepository grupoIntegranteRepository;
    private final ProjetoRepository projetoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final GrupoAvaliadorRepository grupoAvaliadorRepository;
    private final GrupoMapper grupoMapper;
    private final UsuarioAtual usuarioAtual;

    @Override
    @Transactional
    public GrupoResponse cadastrar(CriarGrupoRequest request) {
        String codigo = normalizarCodigo(request.getCodigo());
        validarCodigoUnico(codigo, null);

        Turma turma = buscarTurmaValida(request.getTurmaId());
        Aluno representante = buscarAlunoValido(request.getRepresentanteId());
        boolean ativo = request.getAtivo() == null || Boolean.TRUE.equals(request.getAtivo());
        if (ativo) {
            validarRepresentanteDisponivel(representante.getId(), null);
            validarAlunoDisponivelParaGrupo(representante.getId(), null);
        }
        garantirVinculoTurma(representante, turma);

        Grupo grupo = new Grupo();
        grupo.setNome(normalizarNome(request.getNome()));
        grupo.setCodigo(codigo);
        grupo.setTurma(turma);
        grupo.setRepresentante(representante);
        grupo.setAtivo(ativo);
        Grupo salvo = grupoRepository.save(grupo);
        garantirIntegrante(salvo, representante);
        representante.setRepresentante(Boolean.TRUE);
        return enriquecer(grupoMapper.paraResponse(salvo), salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse buscarPorId(Long id) {
        Grupo grupo = buscarOuFalhar(id);
        garantirLeitura(grupo);
        return enriquecer(grupoMapper.paraResponse(grupo), grupo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar(Long turmaId, Long representanteId, Boolean ativo, String busca) {
        String termo = StringUtils.hasText(busca) ? "%" + busca.trim().toLowerCase(java.util.Locale.ROOT) + "%" : null;
        return grupoRepository.buscar(turmaId, representanteId, ativo, termo).stream()
                .map(grupo -> enriquecer(grupoMapper.paraResponse(grupo), grupo))
                .toList();
    }

    @Override
    @Transactional
    public GrupoResponse atualizar(Long id, AtualizarGrupoRequest request) {
        Grupo grupo = buscarOuFalhar(id);
        String codigo = normalizarCodigo(request.getCodigo());
        validarCodigoUnico(codigo, id);

        Turma turma = buscarTurmaValida(request.getTurmaId());
        Aluno representante = buscarAlunoValido(request.getRepresentanteId());
        if (Boolean.TRUE.equals(request.getAtivo())) {
            validarRepresentanteDisponivel(representante.getId(), id);
            validarAlunoDisponivelParaGrupo(representante.getId(), id);
        }
        garantirVinculoTurma(representante, turma);

        grupo.setNome(normalizarNome(request.getNome()));
        grupo.setCodigo(codigo);
        grupo.setTurma(turma);
        grupo.setRepresentante(representante);
        grupo.setAtivo(request.getAtivo());
        Grupo salvo = grupoRepository.save(grupo);
        garantirIntegrante(salvo, representante);
        representante.setRepresentante(Boolean.TRUE);
        return enriquecer(grupoMapper.paraResponse(salvo), salvo);
    }

    @Override
    @Transactional
    public GrupoResponse inativar(Long id) {
        Grupo grupo = buscarOuFalhar(id);
        grupo.setAtivo(Boolean.FALSE);
        return enriquecer(grupoMapper.paraResponse(grupoRepository.save(grupo)), grupo);
    }

    private GrupoResponse enriquecer(GrupoResponse response, Grupo grupo) {
        response.setQuantidadeIntegrantes((int) grupoIntegranteRepository.countByGrupoId(grupo.getId()));
        response.setTemProjeto(projetoRepository.existsByGrupoId(grupo.getId()));
        List<BigDecimal> notas = avaliacaoRepository.findByGrupoIdComProfessor(grupo.getId()).stream()
                .map(avaliacao -> avaliacao.getNota())
                .toList();
        response.setNotaFinal(media(notas));
        return response;
    }

    private BigDecimal media(List<BigDecimal> notas) {
        if (notas.isEmpty()) {
            return null;
        }
        BigDecimal soma = notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return soma.divide(BigDecimal.valueOf(notas.size()), 2, RoundingMode.HALF_UP);
    }

    private void garantirVinculoTurma(Aluno aluno, Turma turma) {
        if (!alunoTurmaRepository.existsByAlunoIdAndTurmaId(aluno.getId(), turma.getId())) {
            AlunoTurma vinculo = new AlunoTurma();
            vinculo.setAluno(aluno);
            vinculo.setTurma(turma);
            alunoTurmaRepository.save(vinculo);
        }
    }

    private void garantirIntegrante(Grupo grupo, Aluno aluno) {
        if (!grupoIntegranteRepository.existsByGrupoIdAndAlunoId(grupo.getId(), aluno.getId())) {
            GrupoIntegrante integrante = new GrupoIntegrante();
            integrante.setGrupo(grupo);
            integrante.setAluno(aluno);
            grupoIntegranteRepository.save(integrante);
        }
    }

    private void validarAlunoDisponivelParaGrupo(Long alunoId, Long grupoIdAtual) {
        if (grupoIntegranteRepository.existsEmGrupoAtivo(alunoId, grupoIdAtual)) {
            throw new RecursoJaCadastradoException("Este aluno já pertence a um grupo ativo.");
        }
    }

    private Grupo buscarOuFalhar(Long id) {
        return grupoRepository.findByIdComRelacionamentos(id).orElseThrow(GrupoNaoEncontradoException::new);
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
        throw new org.springframework.security.access.AccessDeniedException("Acesso negado.");
    }

    private Turma buscarTurmaValida(Long turmaId) {
        if (turmaId == null) {
            throw new RegraDeNegocioException("A turma é obrigatória.");
        }
        Turma turma = turmaRepository.findByIdComProfessor(turmaId).orElseThrow(TurmaNaoEncontradaException::new);
        if (!Boolean.TRUE.equals(turma.getAtiva())) {
            throw new RegraDeNegocioException("Não é permitido vincular o grupo a uma turma inativa.");
        }
        return turma;
    }

    private Aluno buscarAlunoValido(Long alunoId) {
        if (alunoId == null) {
            throw new RegraDeNegocioException("O representante é obrigatório.");
        }
        Aluno aluno = alunoRepository.findByIdComUsuario(alunoId).orElseThrow(AlunoNaoEncontradoException::new);
        Usuario usuario = aluno.getUsuario();
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido vincular um aluno inativo.");
        }
        if (usuario.getPerfil() != PerfilUsuario.ALUNO) {
            throw new RegraDeNegocioException("O usuário informado não possui perfil ALUNO.");
        }
        return aluno;
    }

    private void validarRepresentanteDisponivel(Long representanteId, Long grupoIdAtual) {
        boolean ocupado = grupoIdAtual == null
                ? grupoRepository.existsByRepresentanteIdAndAtivoTrue(representanteId)
                : grupoRepository.existsByRepresentanteIdAndAtivoTrueAndIdNot(representanteId, grupoIdAtual);
        if (ocupado) {
            throw new RecursoJaCadastradoException("Este aluno já é representante de um grupo ativo.");
        }
    }

    private void validarCodigoUnico(String codigo, Long idAtual) {
        boolean duplicado = idAtual == null
                ? grupoRepository.existsByCodigo(codigo)
                : grupoRepository.existsByCodigoAndIdNot(codigo, idAtual);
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
}
