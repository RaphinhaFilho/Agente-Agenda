package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AtualizarGrupoRequest;
import br.com.desafio.unifacisa.dto.request.CriarGrupoRequest;
import br.com.desafio.unifacisa.dto.response.GrupoResponse;
import br.com.desafio.unifacisa.service.GrupoService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/grupos")
@RequiredArgsConstructor
public class GrupoController {

    private final GrupoService grupoService;

    @PostMapping
    public ResponseEntity<GrupoResponse> cadastrar(@Valid @RequestBody CriarGrupoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(grupoService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<GrupoResponse>> listar(
            @RequestParam(required = false) Long turmaId,
            @RequestParam(required = false) Long representanteId,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String busca
    ) {
        return ResponseEntity.ok(grupoService.listar(turmaId, representanteId, ativo, busca));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrupoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrupoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarGrupoRequest request
    ) {
        return ResponseEntity.ok(grupoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GrupoResponse> inativar(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.inativar(id));
    }
}
