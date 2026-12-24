package br.com.desafio.unifacisa.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {

    private String token;
    private String tipo;
    private long expiraEm;
    private UsuarioResponse usuario;
}
