package br.com.desafio.unifacisa.dto.request;

import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.utils.EmailNormalizador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtualizarUsuarioRequest {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
    private String email;

    @Size(max = 72, message = "A senha deve ter no máximo 72 caracteres.")
    private String senha;

    @NotNull(message = "O perfil é obrigatório.")
    private PerfilUsuario perfil;

    @NotNull(message = "O status ativo é obrigatório.")
    private Boolean ativo;

    public void setEmail(String email) {
        this.email = EmailNormalizador.normalizar(email);
    }
}
