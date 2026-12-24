package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.IntegranteResponse;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Grupo;
import br.com.desafio.unifacisa.model.entity.GrupoIntegrante;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class IntegranteMapper {

    public IntegranteResponse paraResponse(GrupoIntegrante integrante, Grupo grupo) {
        Aluno aluno = integrante.getAluno();
        Usuario usuario = aluno.getUsuario();
        IntegranteResponse response = new IntegranteResponse();
        response.setAlunoId(aluno.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setMatricula(aluno.getMatricula());
        response.setRepresentante(grupo.getRepresentante().getId().equals(aluno.getId()));
        response.setAtivo(usuario.getAtivo());
        response.setDataVinculo(integrante.getDataCriacao());
        return response;
    }
}
