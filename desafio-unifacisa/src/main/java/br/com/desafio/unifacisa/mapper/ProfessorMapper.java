package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class ProfessorMapper {

    public ProfessorResponse paraResponse(Professor professor) {
        Usuario usuario = professor.getUsuario();
        ProfessorResponse response = new ProfessorResponse();
        response.setId(professor.getId());
        response.setUsuarioId(usuario.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setMatricula(professor.getMatricula());
        response.setCurso(professor.getCurso());
        response.setAtivo(usuario.getAtivo());
        response.setDataCriacao(professor.getDataCriacao());
        response.setDataAtualizacao(professor.getDataAtualizacao());
        return response;
    }
}
