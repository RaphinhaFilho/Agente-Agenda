package br.com.desafio.unifacisa.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CriarAlunoRequest {

    @NotNull(message = "O usuário é obrigatório.")
    private Long usuarioId;

    @NotBlank(message = "A matrícula é obrigatória.")
    @Size(max = 50, message = "A matrícula deve ter no máximo 50 caracteres.")
    private String matricula;

    @NotBlank(message = "O curso é obrigatório.")
    @Size(max = 150, message = "O curso deve ter no máximo 150 caracteres.")
    private String curso;

    @Min(value = 1, message = "O período deve ser maior ou igual a 1.")
    @Max(value = 20, message = "O período deve ser menor ou igual a 20.")
    private Integer periodo;

    private Boolean representante;
}
