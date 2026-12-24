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
public class AtualizarGrupoRequest {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @NotBlank(message = "O código é obrigatório.")
    @Size(max = 50, message = "O código deve ter no máximo 50 caracteres.")
    private String codigo;

    @NotNull(message = "A turma é obrigatória.")
    private Long turmaId;

    @NotNull(message = "O representante é obrigatório.")
    private Long representanteId;

    @NotNull(message = "O status ativo é obrigatório.")
    private Boolean ativo;
}
