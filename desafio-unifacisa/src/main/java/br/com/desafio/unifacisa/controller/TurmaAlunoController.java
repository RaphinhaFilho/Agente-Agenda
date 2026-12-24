package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.request.VincularAlunoTurmaRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.service.TurmaAlunoService;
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
@RequestMapping("/api/v1/turmas/{turmaId}/alunos")
@RequiredArgsConstructor
public class TurmaAlunoController {

    private final TurmaAlunoService turmaAlunoService;

    @GetMapping
    public ResponseEntity<List<AlunoResponse>> listar(@PathVariable Long turmaId) {
        return ResponseEntity.ok(turmaAlunoService.listar(turmaId));
    }

    @PostMapping
    public ResponseEntity<AlunoResponse> vincular(
            @PathVariable Long turmaId,
            @Valid @RequestBody VincularAlunoTurmaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turmaAlunoService.vincular(turmaId, request));
    }

    @DeleteMapping("/{alunoId}")
    public ResponseEntity<Void> desvincular(@PathVariable Long turmaId, @PathVariable Long alunoId) {
        turmaAlunoService.desvincular(turmaId, alunoId);
        return ResponseEntity.noContent().build();
    }
}
