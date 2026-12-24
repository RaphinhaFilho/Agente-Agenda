package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.dto.response.MeuGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.mapper.AvaliacaoMapper;
import br.com.desafio.unifacisa.mapper.IntegranteMapper;
import br.com.desafio.unifacisa.mapper.ProjetoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.GrupoIntegrante;
import br.com.desafio.unifacisa.repository.AvaliacaoRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.ProjetoRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.GrupoIntegranteService;
import br.com.desafio.unifacisa.service.MeuGrupoService;
import br.com.desafio.unifacisa.service.ProjetoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MeuGrupoServiceImpl implements MeuGrupoService {

    private final UsuarioAtual usuarioAtual;
    private final GrupoIntegranteRepository grupoIntegranteRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final ProjetoRepository projetoRepository;
    private final IntegranteMapper integranteMapper;
    private final ProjetoMapper projetoMapper;
    private final AvaliacaoMapper avaliacaoMapper;
    private final GrupoIntegranteService grupoIntegranteService;
    private final ProjetoService projetoService;

    @Override
    @Transactional(readOnly = true)
    public Optional<MeuGrupoResponse> consultar() {
        Aluno aluno = usuarioAtual.aluno();
        Optional<GrupoIntegrante> vinculo = grupoIntegranteRepository.findGrupoAtivoDoAluno(aluno.getId());
        if (vinculo.isEmpty()) {
            return Optional.empty();
        }
        Grupo grupo = vinculo.get().getGrupo();
        MeuGrupoResponse response = new MeuGrupoResponse();
        response.setId(grupo.getId());
        response.setNome(grupo.getNome());
        response.setCodigo(grupo.getCodigo());
        response.setAtivo(grupo.getAtivo());
        response.setTurmaId(grupo.getTurma().getId());
        response.setTurmaNome(grupo.getTurma().getNome());
        response.setTurmaCodigo(grupo.getTurma().getCodigo());
        response.setRepresentanteId(grupo.getRepresentante().getId());
        response.setRepresentanteNome(grupo.getRepresentante().getUsuario().getNome());
        response.setRepresentanteMatricula(grupo.getRepresentante().getMatricula());
        response.setRepresentanteDoAluno(grupo.getRepresentante().getId().equals(aluno.getId()));
        var integrantes = grupoIntegranteRepository.findByGrupoIdComAluno(grupo.getId()).stream()
                .map(item -> integranteMapper.paraResponse(item, grupo))
                .toList();
        response.setIntegrantes(integrantes);
        response.setQuantidadeIntegrantes(integrantes.size());
        response.setQuantidadeMinimaIntegrantes(grupo.getTurma().getQuantidadeMinimaIntegrantes());
        response.setQuantidadeMaximaIntegrantes(grupo.getTurma().getQuantidadeMaximaIntegrantes());
        projetoRepository.findByGrupoIdComGrupo(grupo.getId())
                .ifPresent(projeto -> response.setProjeto(projetoMapper.paraResponse(projeto)));
        var avaliacoes = avaliacaoRepository.findByGrupoIdComProfessor(grupo.getId()).stream()
                .map(avaliacaoMapper::paraResponse)
                .toList();
        response.setAvaliacoes(avaliacoes);
        if (!avaliacoes.isEmpty()) {
            BigDecimal soma = avaliacoes.stream()
                    .map(item -> item.getNota())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            response.setNotaFinal(soma.divide(BigDecimal.valueOf(avaliacoes.size()), 2, RoundingMode.HALF_UP));
        }
        return Optional.of(response);
    }

    @Override
    public IntegranteResponse adicionarIntegrante(AdicionarIntegranteRequest request) {
        return grupoIntegranteService.adicionar(grupoDoAluno().getId(), request);
    }

    @Override
    public void removerIntegrante(Long alunoId) {
        grupoIntegranteService.remover(grupoDoAluno().getId(), alunoId);
    }

    @Override
    public ProjetoResponse criarProjeto(SalvarProjetoRequest request) {
        return projetoService.criar(grupoDoAluno().getId(), request);
    }

    @Override
    public ProjetoResponse atualizarProjeto(SalvarProjetoRequest request) {
        return projetoService.atualizar(grupoDoAluno().getId(), request);
    }

    @Override
    public ProjetoResponse enviarArquivo(MultipartFile arquivo) {
        return projetoService.enviarArquivo(grupoDoAluno().getId(), arquivo);
    }

    @Override
    public ResponseEntity<Resource> baixarArquivo() {
        return projetoService.baixarArquivo(grupoDoAluno().getId());
    }

    private Grupo grupoDoAluno() {
        Aluno aluno = usuarioAtual.aluno();
        return grupoIntegranteRepository.findGrupoAtivoDoAluno(aluno.getId())
                .map(GrupoIntegrante::getGrupo)
                .orElseThrow(GrupoNaoEncontradoException::new);
    }
}
