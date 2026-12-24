package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AvaliadorResponse {

    private Long professorId;
    private String nome;
    private String email;
    private String matricula;
    private LocalDateTime dataVinculo;
}
