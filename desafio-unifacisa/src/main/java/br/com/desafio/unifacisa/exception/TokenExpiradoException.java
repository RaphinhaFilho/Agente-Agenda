package br.com.desafio.unifacisa.exception;

public class TokenExpiradoException extends RuntimeException {

    public TokenExpiradoException() {
        super("Token expirado.");
    }
}
