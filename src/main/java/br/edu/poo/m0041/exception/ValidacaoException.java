package br.edu.poo.m0041.exception;

/** Exceção verificada (checked): obriga quem chama a tratar o erro. */
public class ValidacaoException extends Exception {
    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
