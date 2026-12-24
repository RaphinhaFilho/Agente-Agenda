package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.dto.response.MeuGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import br.com.desafio.unifacisa.exception.GrupoNaoEncontradoException;
import br.com.desafio.unifacisa.service.MeuGrupoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/meu-grupo")
@RequiredArgsConstructor
public class MeuGrupoController {

    private final MeuGrupoService meuGrupoService;

    @GetMapping
    public ResponseEntity<MeuGrupoResponse> consultar() {
        return meuGrupoService.consultar()
                .map(ResponseEntity::ok)
                .orElseThrow(GrupoNaoEncontradoException::new);
    }

    @PostMapping("/integrantes")
    public ResponseEntity<IntegranteResponse> adicionarIntegrante(
            @Valid @RequestBody AdicionarIntegranteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(meuGrupoService.adicionarIntegrante(request));
    }

    @DeleteMapping("/integrantes/{alunoId}")
    public ResponseEntity<Void> removerIntegrante(@PathVariable Long alunoId) {
        meuGrupoService.removerIntegrante(alunoId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/projeto")
    public ResponseEntity<ProjetoResponse> criarProjeto(@Valid @RequestBody SalvarProjetoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(meuGrupoService.criarProjeto(request));
    }

    @PutMapping("/projeto")
    public ResponseEntity<ProjetoResponse> atualizarProjeto(@Valid @RequestBody SalvarProjetoRequest request) {
        return ResponseEntity.ok(meuGrupoService.atualizarProjeto(request));
    }

    @PostMapping(value = "/projeto/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjetoResponse> enviarArquivo(@RequestPart("arquivo") MultipartFile arquivo) {
        return ResponseEntity.ok(meuGrupoService.enviarArquivo(arquivo));
    }

    @GetMapping("/projeto/arquivo")
    public ResponseEntity<Resource> baixarArquivo() {
        return meuGrupoService.baixarArquivo();
    }
}
