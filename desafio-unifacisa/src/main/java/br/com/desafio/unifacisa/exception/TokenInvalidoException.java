package br.com.desafio.unifacisa.exception;

public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException() {
        super("Token inválido.");
    }

    public TokenInvalidoException(String mensagem) {
        super(mensagem);
    }
}
