package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.SalvarProjetoRequest;
import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import br.com.desafio.unifacisa.service.ProjetoService;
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
@RequestMapping("/api/v1/grupos/{grupoId}/projeto")
@RequiredArgsConstructor
public class ProjetoController {

    private final ProjetoService projetoService;

    @GetMapping
    public ResponseEntity<ProjetoResponse> consultar(@PathVariable Long grupoId) {
        return ResponseEntity.ok(projetoService.consultar(grupoId));
    }

    @PostMapping
    public ResponseEntity<ProjetoResponse> criar(
            @PathVariable Long grupoId,
            @Valid @RequestBody SalvarProjetoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.criar(grupoId, request));
    }

    @PutMapping
    public ResponseEntity<ProjetoResponse> atualizar(
            @PathVariable Long grupoId,
            @Valid @RequestBody SalvarProjetoRequest request
    ) {
        return ResponseEntity.ok(projetoService.atualizar(grupoId, request));
    }

    @PostMapping(value = "/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjetoResponse> enviarArquivo(
            @PathVariable Long grupoId,
            @RequestPart("arquivo") MultipartFile arquivo
    ) {
        return ResponseEntity.ok(projetoService.enviarArquivo(grupoId, arquivo));
    }

    @GetMapping("/arquivo")
    public ResponseEntity<Resource> baixarArquivo(@PathVariable Long grupoId) {
        return projetoService.baixarArquivo(grupoId);
    }

    @DeleteMapping("/arquivo")
    public ResponseEntity<ProjetoResponse> removerArquivo(@PathVariable Long grupoId) {
        return ResponseEntity.ok(projetoService.removerArquivo(grupoId));
    }
}
