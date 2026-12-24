package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtualizarAlunoRequest;
import br.com.desafio.unifacisa.dto.request.CriarAlunoRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;

import java.util.List;

public interface AlunoService {

    AlunoResponse cadastrar(CriarAlunoRequest request);

    AlunoResponse buscarPorId(Long id);

    List<AlunoResponse> listar();

    AlunoResponse atualizar(Long id, AtualizarAlunoRequest request);

    AlunoResponse remover(Long id);
}
