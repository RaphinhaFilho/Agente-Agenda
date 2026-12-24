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
public class AtualizarTurmaRequest {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @NotBlank(message = "O código é obrigatório.")
    @Size(max = 50, message = "O código deve ter no máximo 50 caracteres.")
    private String codigo;

    @Size(max = 150, message = "O curso deve ter no máximo 150 caracteres.")
    private String curso;

    @Min(value = 1, message = "O período deve ser maior ou igual a 1.")
    @Max(value = 20, message = "O período deve ser menor ou igual a 20.")
    private Integer periodo;

    @NotNull(message = "O ano é obrigatório.")
    @Min(value = 2000, message = "O ano deve ser maior ou igual a 2000.")
    @Max(value = 2100, message = "O ano deve ser menor ou igual a 2100.")
    private Integer ano;

    @NotNull(message = "O semestre é obrigatório.")
    @Min(value = 1, message = "O semestre deve ser 1 ou 2.")
    @Max(value = 2, message = "O semestre deve ser 1 ou 2.")
    private Integer semestre;

    @NotNull(message = "O professor responsável é obrigatório.")
    private Long professorResponsavelId;

    @Min(value = 1, message = "A quantidade mínima deve ser maior ou igual a 1.")
    @Max(value = 20, message = "A quantidade mínima deve ser menor ou igual a 20.")
    private Integer quantidadeMinimaIntegrantes;

    @Min(value = 1, message = "A quantidade máxima deve ser maior ou igual a 1.")
    @Max(value = 20, message = "A quantidade máxima deve ser menor ou igual a 20.")
    private Integer quantidadeMaximaIntegrantes;

    @NotNull(message = "O status ativo é obrigatório.")
    private Boolean ativa;
}
