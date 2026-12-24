package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ProjetoResponse {

    private Long id;
    private Long grupoId;
    private String titulo;
    private String descricao;
    private String link;
    private String nomeArquivo;
    private String tipoArquivo;
    private Long tamanhoArquivo;
    private Boolean possuiArquivo;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
