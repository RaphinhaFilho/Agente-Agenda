package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AtualizarTurmaRequest;
import br.com.desafio.unifacisa.dto.request.CriarTurmaRequest;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.service.TurmaService;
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
@RequestMapping("/api/v1/turmas")
@RequiredArgsConstructor
public class TurmaController {

    private final TurmaService turmaService;

    @PostMapping
    public ResponseEntity<TurmaResponse> cadastrar(@Valid @RequestBody CriarTurmaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turmaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<TurmaResponse>> listar(
            @RequestParam(required = false) Long professorResponsavelId,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer semestre,
            @RequestParam(required = false) Boolean ativa,
            @RequestParam(required = false) String busca
    ) {
        return ResponseEntity.ok(turmaService.listar(professorResponsavelId, ano, semestre, ativa, busca));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurmaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(turmaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TurmaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarTurmaRequest request
    ) {
        return ResponseEntity.ok(turmaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TurmaResponse> inativar(@PathVariable Long id) {
        return ResponseEntity.ok(turmaService.inativar(id));
    }
}
