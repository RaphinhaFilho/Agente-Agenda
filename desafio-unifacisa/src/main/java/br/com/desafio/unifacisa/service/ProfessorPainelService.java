package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.response.ProfessorGrupoResponse;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.dto.response.TurmaResponse;

import java.util.List;

public interface ProfessorPainelService {

    ProfessorResponse me();

    List<TurmaResponse> turmas();

    List<ProfessorGrupoResponse> grupos();
}
