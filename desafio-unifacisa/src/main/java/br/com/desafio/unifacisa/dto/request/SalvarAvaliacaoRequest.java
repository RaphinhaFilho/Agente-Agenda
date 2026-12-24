package br.com.desafio.unifacisa.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class SalvarAvaliacaoRequest {

    @NotNull(message = "A nota é obrigatória.")
    @DecimalMin(value = "0.00", message = "A nota deve ser maior ou igual a 0.")
    @DecimalMax(value = "10.00", message = "A nota deve ser menor ou igual a 10.")
    private BigDecimal nota;

    @Size(max = 2000, message = "O comentário deve ter no máximo 2000 caracteres.")
    private String comentario;
}
