package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtribuirAvaliadorRequest;
import br.com.desafio.unifacisa.dto.request.SalvarAvaliacaoRequest;
import br.com.desafio.unifacisa.dto.response.AvaliacaoResponse;
import br.com.desafio.unifacisa.dto.response.AvaliadorResponse;

import java.util.List;

public interface AvaliacaoService {

    List<AvaliadorResponse> listarAvaliadores(Long grupoId);

    AvaliadorResponse atribuir(Long grupoId, AtribuirAvaliadorRequest request);

    void removerAvaliador(Long grupoId, Long professorId);

    List<AvaliacaoResponse> listar(Long grupoId);

    AvaliacaoResponse criar(Long grupoId, SalvarAvaliacaoRequest request);

    AvaliacaoResponse atualizar(Long avaliacaoId, SalvarAvaliacaoRequest request);
}
