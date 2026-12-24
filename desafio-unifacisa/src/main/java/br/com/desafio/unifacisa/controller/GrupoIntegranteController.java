package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.service.GrupoIntegranteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/grupos/{grupoId}/integrantes")
@RequiredArgsConstructor
public class GrupoIntegranteController {

    private final GrupoIntegranteService grupoIntegranteService;

    @GetMapping
    public ResponseEntity<List<IntegranteResponse>> listar(@PathVariable Long grupoId) {
        return ResponseEntity.ok(grupoIntegranteService.listar(grupoId));
    }

    @PostMapping
    public ResponseEntity<IntegranteResponse> adicionar(
            @PathVariable Long grupoId,
            @Valid @RequestBody AdicionarIntegranteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(grupoIntegranteService.adicionar(grupoId, request));
    }

    @DeleteMapping("/{alunoId}")
    public ResponseEntity<Void> remover(@PathVariable Long grupoId, @PathVariable Long alunoId) {
        grupoIntegranteService.remover(grupoId, alunoId);
        return ResponseEntity.noContent().build();
    }
}
