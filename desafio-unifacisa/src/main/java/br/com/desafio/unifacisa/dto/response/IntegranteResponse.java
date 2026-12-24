package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class IntegranteResponse {

    private Long alunoId;
    private String nome;
    private String email;
    private String matricula;
    private Boolean representante;
    private Boolean ativo;
    private LocalDateTime dataVinculo;
}
