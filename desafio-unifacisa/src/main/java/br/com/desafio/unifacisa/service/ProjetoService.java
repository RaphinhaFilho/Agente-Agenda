package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface ProjetoService {

    ProjetoResponse consultar(Long grupoId);

    ProjetoResponse criar(Long grupoId, SalvarProjetoRequest request);

    ProjetoResponse atualizar(Long grupoId, SalvarProjetoRequest request);

    ProjetoResponse enviarArquivo(Long grupoId, MultipartFile arquivo);

    ResponseEntity<Resource> baixarArquivo(Long grupoId);

    ProjetoResponse removerArquivo(Long grupoId);
}
