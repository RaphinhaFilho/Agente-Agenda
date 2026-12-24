package br.com.desafio.unifacisa.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CriarProfessorRequest {

    @NotNull(message = "O usuário é obrigatório.")
    private Long usuarioId;

    @NotBlank(message = "A matrícula é obrigatória.")
    @Size(max = 50, message = "A matrícula deve ter no máximo 50 caracteres.")
    private String matricula;

    @Size(max = 150, message = "O curso deve ter no máximo 150 caracteres.")
    private String curso;
}
