package br.com.desafio.unifacisa.exception;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class ErroResponse {

    private int status;
    private String codigo;
    private String mensagem;
    private Instant timestamp;
    private String path;
}
