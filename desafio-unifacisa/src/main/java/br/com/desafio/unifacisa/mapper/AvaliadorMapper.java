package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.AvaliadorResponse;
import br.com.desafio.unifacisa.model.entity.GrupoAvaliador;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class AvaliadorMapper {

    public AvaliadorResponse paraResponse(GrupoAvaliador vinculo) {
        Professor professor = vinculo.getProfessor();
        Usuario usuario = professor.getUsuario();
        AvaliadorResponse response = new AvaliadorResponse();
        response.setProfessorId(professor.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setMatricula(professor.getMatricula());
        response.setDataVinculo(vinculo.getDataCriacao());
        return response;
    }
}
