package br.com.desafio.unifacisa.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtribuirAvaliadorRequest {

    @NotNull(message = "O professor é obrigatório.")
    private Long professorId;
}
