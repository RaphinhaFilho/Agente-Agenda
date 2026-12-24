package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.GrupoResponse;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.Turma;
import org.springframework.stereotype.Component;

@Component
public class GrupoMapper {

    public GrupoResponse paraResponse(Grupo grupo) {
        Turma turma = grupo.getTurma();
        Aluno representante = grupo.getRepresentante();

        GrupoResponse response = new GrupoResponse();
        response.setId(grupo.getId());
        response.setNome(grupo.getNome());
        response.setCodigo(grupo.getCodigo());
        response.setTurmaId(turma.getId());
        response.setTurmaNome(turma.getNome());
        response.setRepresentanteId(representante.getId());
        response.setRepresentanteNome(representante.getUsuario().getNome());
        response.setRepresentanteMatricula(representante.getMatricula());
        response.setAtivo(grupo.getAtivo());
        response.setDataCriacao(grupo.getDataCriacao());
        response.setDataAtualizacao(grupo.getDataAtualizacao());
        return response;
    }
}
