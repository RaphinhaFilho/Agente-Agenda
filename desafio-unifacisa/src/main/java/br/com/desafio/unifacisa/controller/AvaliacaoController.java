package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AtribuirAvaliadorRequest;
import br.com.desafio.unifacisa.dto.request.SalvarAvaliacaoRequest;
import br.com.desafio.unifacisa.dto.response.AvaliacaoResponse;
import br.com.desafio.unifacisa.dto.response.AvaliadorResponse;
import br.com.desafio.unifacisa.service.AvaliacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    @GetMapping("/api/v1/grupos/{grupoId}/avaliadores")
    public ResponseEntity<List<AvaliadorResponse>> listarAvaliadores(@PathVariable Long grupoId) {
        return ResponseEntity.ok(avaliacaoService.listarAvaliadores(grupoId));
    }

    @PostMapping("/api/v1/grupos/{grupoId}/avaliadores")
    public ResponseEntity<AvaliadorResponse> atribuir(
            @PathVariable Long grupoId,
            @Valid @RequestBody AtribuirAvaliadorRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacaoService.atribuir(grupoId, request));
    }

    @DeleteMapping("/api/v1/grupos/{grupoId}/avaliadores/{professorId}")
    public ResponseEntity<Void> removerAvaliador(@PathVariable Long grupoId, @PathVariable Long professorId) {
        avaliacaoService.removerAvaliador(grupoId, professorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/grupos/{grupoId}/avaliacoes")
    public ResponseEntity<List<AvaliacaoResponse>> listar(@PathVariable Long grupoId) {
        return ResponseEntity.ok(avaliacaoService.listar(grupoId));
    }

    @PostMapping("/api/v1/grupos/{grupoId}/avaliacoes")
    public ResponseEntity<AvaliacaoResponse> criar(
            @PathVariable Long grupoId,
            @Valid @RequestBody SalvarAvaliacaoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacaoService.criar(grupoId, request));
    }

    @PutMapping("/api/v1/avaliacoes/{id}")
    public ResponseEntity<AvaliacaoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody SalvarAvaliacaoRequest request
    ) {
        return ResponseEntity.ok(avaliacaoService.atualizar(id, request));
    }
}
