package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.AtualizarProfessorRequest;
import br.com.desafio.unifacisa.dto.request.CriarProfessorRequest;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.service.ProfessorService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/professores")
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService professorService;

    @PostMapping
    public ResponseEntity<ProfessorResponse> cadastrar(@Valid @RequestBody CriarProfessorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(professorService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ProfessorResponse>> listar() {
        return ResponseEntity.ok(professorService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfessorResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfessorResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarProfessorRequest request
    ) {
        return ResponseEntity.ok(professorService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ProfessorResponse> remover(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.remover(id));
    }
}
