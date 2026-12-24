package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.AvaliacaoResponse;
import br.com.desafio.unifacisa.model.entity.Avaliacao;
import org.springframework.stereotype.Component;

@Component
public class AvaliacaoMapper {

    public AvaliacaoResponse paraResponse(Avaliacao avaliacao) {
        AvaliacaoResponse response = new AvaliacaoResponse();
        response.setId(avaliacao.getId());
        response.setGrupoId(avaliacao.getGrupo().getId());
        response.setProfessorId(avaliacao.getProfessor().getId());
        response.setProfessorNome(avaliacao.getProfessor().getUsuario().getNome());
        response.setNota(avaliacao.getNota());
        response.setComentario(avaliacao.getComentario());
        response.setDataCriacao(avaliacao.getDataCriacao());
        response.setDataAtualizacao(avaliacao.getDataAtualizacao());
        return response;
    }
}
