package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.response.ProfessorGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.service.ProfessorPainelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/professor")
@RequiredArgsConstructor
public class ProfessorPainelController {

    private final ProfessorPainelService professorPainelService;

    @GetMapping("/me")
    public ResponseEntity<ProfessorResponse> me() {
        return ResponseEntity.ok(professorPainelService.me());
    }

    @GetMapping("/turmas")
    public ResponseEntity<List<TurmaResponse>> turmas() {
        return ResponseEntity.ok(professorPainelService.turmas());
    }

    @GetMapping("/grupos")
    public ResponseEntity<List<ProfessorGrupoResponse>> grupos() {
        return ResponseEntity.ok(professorPainelService.grupos());
    }
}
