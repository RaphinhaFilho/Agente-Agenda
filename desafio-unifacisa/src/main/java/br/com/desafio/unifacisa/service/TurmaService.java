package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtualizarTurmaRequest;
import br.com.desafio.unifacisa.dto.request.CriarTurmaRequest;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;

import java.util.List;

public interface TurmaService {

    TurmaResponse cadastrar(CriarTurmaRequest request);

    TurmaResponse buscarPorId(Long id);

    List<TurmaResponse> listar(
            Long professorResponsavelId,
            Integer ano,
            Integer semestre,
            Boolean ativa,
            String busca
    );

    TurmaResponse atualizar(Long id, AtualizarTurmaRequest request);

    TurmaResponse inativar(Long id);
}
