package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AdicionarIntegranteRequest;
import br.com.desafio.unifacisa.dto.response.IntegranteResponse;

import java.util.List;

public interface GrupoIntegranteService {

    List<IntegranteResponse> listar(Long grupoId);

    IntegranteResponse adicionar(Long grupoId, AdicionarIntegranteRequest request);

    void remover(Long grupoId, Long alunoId);
}
