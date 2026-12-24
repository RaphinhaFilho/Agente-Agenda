package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class GrupoResponse {

    private Long id;
    private String nome;
    private String codigo;
    private Long turmaId;
    private String turmaNome;
    private Long representanteId;
    private String representanteNome;
    private String representanteMatricula;
    private Boolean ativo;
    private Integer quantidadeIntegrantes;
    private Boolean temProjeto;
    private BigDecimal notaFinal;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
