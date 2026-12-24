package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtualizarProfessorRequest;
import br.com.desafio.unifacisa.dto.request.CriarProfessorRequest;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;

import java.util.List;

public interface ProfessorService {

    ProfessorResponse cadastrar(CriarProfessorRequest request);

    ProfessorResponse buscarPorId(Long id);

    List<ProfessorResponse> listar();

    ProfessorResponse atualizar(Long id, AtualizarProfessorRequest request);

    ProfessorResponse remover(Long id);
}
