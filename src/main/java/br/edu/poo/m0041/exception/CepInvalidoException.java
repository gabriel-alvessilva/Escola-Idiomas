package br.edu.poo.m0041.exception;

/** Exceção verificada (checked): obriga quem chama a tratar o erro. */
public class CepInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public CepInvalidoException(String mensagem) {
        super(mensagem);
    }
}
