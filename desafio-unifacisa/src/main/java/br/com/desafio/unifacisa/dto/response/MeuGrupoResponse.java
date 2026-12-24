package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class MeuGrupoResponse {

    private Long id;
    private String nome;
    private String codigo;
    private Boolean ativo;
    private Long turmaId;
    private String turmaNome;
    private String turmaCodigo;
    private Long representanteId;
    private String representanteNome;
    private String representanteMatricula;
    private Boolean representanteDoAluno;
    private Integer quantidadeIntegrantes;
    private Integer quantidadeMinimaIntegrantes;
    private Integer quantidadeMaximaIntegrantes;
    private List<IntegranteResponse> integrantes = new ArrayList<>();
    private ProjetoResponse projeto;
    private List<AvaliacaoResponse> avaliacoes = new ArrayList<>();
    private BigDecimal notaFinal;
}
