package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.TurmaResponse;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class TurmaMapper {

    public TurmaResponse paraResponse(Turma turma) {
        Professor professor = turma.getProfessorResponsavel();
        Usuario usuario = professor.getUsuario();

        TurmaResponse response = new TurmaResponse();
        response.setId(turma.getId());
        response.setNome(turma.getNome());
        response.setCodigo(turma.getCodigo());
        response.setCurso(turma.getCurso());
        response.setPeriodo(turma.getPeriodo());
        response.setAno(turma.getAno());
        response.setSemestre(turma.getSemestre());
        response.setProfessorResponsavelId(professor.getId());
        response.setProfessorNome(usuario.getNome());
        response.setProfessorEmail(usuario.getEmail());
        response.setAtiva(turma.getAtiva());
        response.setQuantidadeMinimaIntegrantes(turma.getQuantidadeMinimaIntegrantes());
        response.setQuantidadeMaximaIntegrantes(turma.getQuantidadeMaximaIntegrantes());
        response.setDataCriacao(turma.getDataCriacao());
        response.setDataAtualizacao(turma.getDataAtualizacao());
        return response;
    }
}
