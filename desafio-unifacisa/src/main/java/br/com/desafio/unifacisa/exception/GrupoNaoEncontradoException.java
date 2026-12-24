package br.com.desafio.unifacisa.exception;

public class GrupoNaoEncontradoException extends RuntimeException {

    public GrupoNaoEncontradoException() {
        super("Grupo não encontrado.");
    }
}
