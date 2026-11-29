package br.edu.poo.m0041.exception;

public class RegistroNaoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    public RegistroNaoEncontradoException(String entidade, int id) {
        super(entidade + " com ID " + id + " não foi encontrado(a).");
    }
}
