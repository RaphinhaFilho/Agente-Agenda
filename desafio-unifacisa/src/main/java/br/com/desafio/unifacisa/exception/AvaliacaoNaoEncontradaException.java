package br.com.desafio.unifacisa.exception;

public class AvaliacaoNaoEncontradaException extends RuntimeException {

    public AvaliacaoNaoEncontradaException() {
        super("Avaliação não encontrada.");
    }
}
