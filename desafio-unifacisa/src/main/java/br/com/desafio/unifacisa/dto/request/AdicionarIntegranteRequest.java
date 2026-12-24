package br.com.desafio.unifacisa.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AdicionarIntegranteRequest {

    @NotBlank(message = "A matrícula é obrigatória.")
    @Size(max = 50, message = "A matrícula deve ter no máximo 50 caracteres.")
    private String matricula;

    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
    private String email;

    @Size(max = 150, message = "O curso deve ter no máximo 150 caracteres.")
    private String curso;

    private Integer periodo;
}
