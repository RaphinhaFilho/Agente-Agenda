package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.dto.response.MeuGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface MeuGrupoService {

    Optional<MeuGrupoResponse> consultar();

    IntegranteResponse adicionarIntegrante(AdicionarIntegranteRequest request);

    void removerIntegrante(Long alunoId);

    ProjetoResponse criarProjeto(SalvarProjetoRequest request);

    ProjetoResponse atualizarProjeto(SalvarProjetoRequest request);

    ProjetoResponse enviarArquivo(MultipartFile arquivo);

    ResponseEntity<Resource> baixarArquivo();
}
