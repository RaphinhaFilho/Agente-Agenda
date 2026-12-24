package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AlunoResponse {

    private Long id;
    private Long usuarioId;
    private String nome;
    private String email;
    private String matricula;
    private String curso;
    private Integer periodo;
    private Boolean representante;
    private Boolean ativo;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
