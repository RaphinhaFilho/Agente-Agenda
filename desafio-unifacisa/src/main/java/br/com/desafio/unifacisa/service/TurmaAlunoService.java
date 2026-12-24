package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.VincularAlunoTurmaRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;

import java.util.List;

public interface TurmaAlunoService {

    List<AlunoResponse> listar(Long turmaId);

    AlunoResponse vincular(Long turmaId, VincularAlunoTurmaRequest request);

    void desvincular(Long turmaId, Long alunoId);
}
