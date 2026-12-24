package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.config.StorageProperties;
import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.ProjetoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.mapper.ProjetoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.Projeto;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.GrupoAvaliadorRepository;
import br.com.desafio.unifacisa.repository.GrupoIntegranteRepository;
import br.com.desafio.unifacisa.repository.GrupoRepository;
import br.com.desafio.unifacisa.repository.ProjetoRepository;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import br.com.desafio.unifacisa.service.ProjetoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final GrupoRepository grupoRepository;
    private final ProjetoRepository projetoRepository;
    private final GrupoIntegranteRepository grupoIntegranteRepository;
    private final GrupoAvaliadorRepository grupoAvaliadorRepository;
    private final ProjetoMapper projetoMapper;
    private final UsuarioAtual usuarioAtual;
    private final StorageProperties storageProperties;

    @Override
    @Transactional(readOnly = true)
    public ProjetoResponse consultar(Long grupoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirLeitura(grupo);
        return projetoMapper.paraResponse(buscarProjeto(grupoId));
    }

    @Override
    @Transactional
    public ProjetoResponse criar(Long grupoId, SalvarProjetoRequest request) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        validarGrupoAtivo(grupo);
        if (projetoRepository.existsByGrupoId(grupoId)) {
            throw new RecursoJaCadastradoException("Este grupo já possui projeto.");
        }
        long integrantes = grupoIntegranteRepository.countByGrupoId(grupoId);
        Integer minimo = grupo.getTurma().getQuantidadeMinimaIntegrantes();
        if (minimo != null && integrantes < minimo) {
            throw new RegraDeNegocioException("O grupo ainda não atingiu a quantidade mínima de integrantes.");
        }
        Projeto projeto = new Projeto();
        projeto.setGrupo(grupo);
        preencher(projeto, request);
        return projetoMapper.paraResponse(projetoRepository.save(projeto));
    }

    @Override
    @Transactional
    public ProjetoResponse atualizar(Long grupoId, SalvarProjetoRequest request) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        validarGrupoAtivo(grupo);
        Projeto projeto = buscarProjeto(grupoId);
        preencher(projeto, request);
        return projetoMapper.paraResponse(projetoRepository.save(projeto));
    }

    @Override
    @Transactional
    public ProjetoResponse enviarArquivo(Long grupoId, MultipartFile arquivo) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        validarGrupoAtivo(grupo);
        Projeto projeto = buscarProjeto(grupoId);
        validarPdf(arquivo);
        Path destino = salvarArquivo(grupoId, arquivo);
        excluirArquivo(projeto.getCaminhoArquivo());
        projeto.setNomeArquivo(arquivo.getOriginalFilename());
        projeto.setCaminhoArquivo(destino.toString());
        projeto.setTipoArquivo(MediaType.APPLICATION_PDF_VALUE);
        projeto.setTamanhoArquivo(arquivo.getSize());
        return projetoMapper.paraResponse(projetoRepository.save(projeto));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> baixarArquivo(Long grupoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirLeitura(grupo);
        Projeto projeto = buscarProjeto(grupoId);
        if (!StringUtils.hasText(projeto.getCaminhoArquivo())) {
            throw new RegraDeNegocioException("Este projeto ainda não possui arquivo.");
        }
        Path caminho = Path.of(projeto.getCaminhoArquivo());
        if (!Files.exists(caminho)) {
            throw new RegraDeNegocioException("O arquivo do projeto não foi encontrado no armazenamento.");
        }
        Resource resource = new FileSystemResource(caminho);
        String nome = StringUtils.hasText(projeto.getNomeArquivo()) ? projeto.getNomeArquivo() : "projeto.pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                .body(resource);
    }

    @Override
    @Transactional
    public ProjetoResponse removerArquivo(Long grupoId) {
        Grupo grupo = buscarGrupo(grupoId);
        garantirEdicao(grupo);
        Projeto projeto = buscarProjeto(grupoId);
        excluirArquivo(projeto.getCaminhoArquivo());
        projeto.setNomeArquivo(null);
        projeto.setCaminhoArquivo(null);
        projeto.setTipoArquivo(null);
        projeto.setTamanhoArquivo(null);
        return projetoMapper.paraResponse(projetoRepository.save(projeto));
    }

    private void preencher(Projeto projeto, SalvarProjetoRequest request) {
        projeto.setTitulo(request.getTitulo().trim());
        projeto.setDescricao(StringUtils.hasText(request.getDescricao()) ? request.getDescricao().trim() : null);
        projeto.setLink(StringUtils.hasText(request.getLink()) ? request.getLink().trim() : null);
    }

    private void validarPdf(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraDeNegocioException("O arquivo PDF é obrigatório.");
        }
        if (arquivo.getSize() > storageProperties.getMaxFileSizeBytes()) {
            throw new RegraDeNegocioException("O arquivo excede o tamanho máximo permitido.");
        }
        String nome = arquivo.getOriginalFilename() == null ? "" : arquivo.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!nome.endsWith(".pdf")) {
            throw new RegraDeNegocioException("Apenas arquivos PDF são permitidos.");
        }
        String contentType = arquivo.getContentType();
        if (contentType != null
                && !contentType.equalsIgnoreCase(MediaType.APPLICATION_PDF_VALUE)
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new RegraDeNegocioException("Apenas arquivos PDF são permitidos.");
        }
        try (InputStream input = arquivo.getInputStream()) {
            byte[] cabecalho = input.readNBytes(4);
            if (cabecalho.length < 4 || cabecalho[0] != '%' || cabecalho[1] != 'P' || cabecalho[2] != 'D' || cabecalho[3] != 'F') {
                throw new RegraDeNegocioException("Apenas arquivos PDF são permitidos.");
            }
        } catch (IOException ex) {
            throw new RegraDeNegocioException("Não foi possível ler o arquivo enviado.");
        }
    }

    private Path salvarArquivo(Long grupoId, MultipartFile arquivo) {
        try {
            Path diretorio = Path.of(storageProperties.getProjectsDirectory()).toAbsolutePath().normalize().resolve(String.valueOf(grupoId));
            Files.createDirectories(diretorio);
            Path destino = diretorio.resolve(UUID.randomUUID() + ".pdf");
            try (InputStream input = arquivo.getInputStream()) {
                Files.copy(input, destino, StandardCopyOption.REPLACE_EXISTING);
            }
            return destino;
        } catch (IOException ex) {
            throw new RegraDeNegocioException("Não foi possível armazenar o arquivo do projeto.");
        }
    }

    private void excluirArquivo(String caminho) {
        if (!StringUtils.hasText(caminho)) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(caminho));
        } catch (IOException ignored) {
            // O metadado é limpo mesmo se o arquivo físico já não existir.
        }
    }

    private Projeto buscarProjeto(Long grupoId) {
        return projetoRepository.findByGrupoIdComGrupo(grupoId).orElseThrow(ProjetoNaoEncontradoException::new);
    }

    private Grupo buscarGrupo(Long grupoId) {
        return grupoRepository.findByIdComRelacionamentos(grupoId).orElseThrow(GrupoNaoEncontradoException::new);
    }

    private void validarGrupoAtivo(Grupo grupo) {
        if (!Boolean.TRUE.equals(grupo.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido alterar o projeto de um grupo inativo.");
        }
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
        throw new org.springframework.security.access.AccessDeniedException("Acesso negado.");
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
        throw new org.springframework.security.access.AccessDeniedException("Acesso negado.");
    }
}
