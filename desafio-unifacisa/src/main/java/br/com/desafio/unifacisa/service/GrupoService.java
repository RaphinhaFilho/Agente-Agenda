package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtualizarGrupoRequest;
import br.com.desafio.unifacisa.dto.request.CriarGrupoRequest;
import br.com.desafio.unifacisa.dto.response.GrupoResponse;

import java.util.List;

public interface GrupoService {

    GrupoResponse cadastrar(CriarGrupoRequest request);

    GrupoResponse buscarPorId(Long id);

    List<GrupoResponse> listar(Long turmaId, Long representanteId, Boolean ativo, String busca);

    GrupoResponse atualizar(Long id, AtualizarGrupoRequest request);

    GrupoResponse inativar(Long id);
}
