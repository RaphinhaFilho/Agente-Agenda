package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class AlunoMapper {

    public AlunoResponse paraResponse(Aluno aluno) {
        Usuario usuario = aluno.getUsuario();
        AlunoResponse response = new AlunoResponse();
        response.setId(aluno.getId());
        response.setUsuarioId(usuario.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setMatricula(aluno.getMatricula());
        response.setCurso(aluno.getCurso());
        response.setPeriodo(aluno.getPeriodo());
        response.setRepresentante(aluno.getRepresentante());
        response.setAtivo(usuario.getAtivo());
        response.setDataCriacao(aluno.getDataCriacao());
        response.setDataAtualizacao(aluno.getDataAtualizacao());
        return response;
    }
}
