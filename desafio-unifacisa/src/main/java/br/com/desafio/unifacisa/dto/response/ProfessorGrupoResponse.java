package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ProfessorGrupoResponse {

    private Long id;
    private String nome;
    private String codigo;
    private Long turmaId;
    private String turmaNome;
    private String representanteNome;
    private Boolean ativo;
    private Boolean temProjeto;
    private Boolean avaliadoPorMim;
    private BigDecimal minhaNota;
    private BigDecimal notaFinal;
}
