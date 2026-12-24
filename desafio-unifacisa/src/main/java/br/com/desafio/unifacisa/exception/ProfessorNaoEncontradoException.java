package br.com.desafio.unifacisa.exception;

public class ProfessorNaoEncontradoException extends RuntimeException {

    public ProfessorNaoEncontradoException() {
        super("Professor não encontrado.");
    }
}
