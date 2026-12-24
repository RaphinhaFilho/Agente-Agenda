package br.com.desafio.unifacisa.controller;

import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.mapper.AlunoMapper;
import br.com.desafio.unifacisa.security.UsuarioAtual;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/aluno")
@RequiredArgsConstructor
public class AlunoPainelController {

    private final UsuarioAtual usuarioAtual;
    private final AlunoMapper alunoMapper;

    @GetMapping("/me")
    public ResponseEntity<AlunoResponse> me() {
        return ResponseEntity.ok(alunoMapper.paraResponse(usuarioAtual.aluno()));
    }
}
