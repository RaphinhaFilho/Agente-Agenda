package br.com.desafio.unifacisa.exception;

public class ProjetoNaoEncontradoException extends RuntimeException {

    public ProjetoNaoEncontradoException() {
        super("Projeto não encontrado.");
    }
}
