package br.com.desafio.unifacisa.exception;

public class UsuarioInativoException extends RuntimeException {

    public UsuarioInativoException() {
        super("Usuário inativo.");
    }
}
