package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TurmaResponse {

    private Long id;
    private String nome;
    private String codigo;
    private String curso;
    private Integer periodo;
    private Integer ano;
    private Integer semestre;
    private Long professorResponsavelId;
    private String professorNome;
    private String professorEmail;
    private Boolean ativa;
    private Integer quantidadeMinimaIntegrantes;
    private Integer quantidadeMaximaIntegrantes;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
