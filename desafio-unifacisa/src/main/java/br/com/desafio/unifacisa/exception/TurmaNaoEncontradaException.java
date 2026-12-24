package br.com.desafio.unifacisa.exception;

public class TurmaNaoEncontradaException extends RuntimeException {

    public TurmaNaoEncontradaException() {
        super("Turma não encontrada.");
    }
}
