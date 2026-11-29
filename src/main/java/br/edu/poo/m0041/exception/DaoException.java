package br.edu.poo.m0041.exception;

/** Exceção não verificada: encapsula erros de SQL para não poluir o código com try/catch. */
public class DaoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
