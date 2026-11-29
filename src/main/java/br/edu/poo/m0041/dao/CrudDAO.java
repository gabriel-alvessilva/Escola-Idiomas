package br.edu.poo.m0041.dao;

import br.edu.poo.m0041.exception.RegistroNaoEncontradoException;

import java.util.List;

/** Contrato do padrão DAO: todo DAO oferece o CRUD completo. */
public interface CrudDAO<T> {
    void inserir(T objeto);

    List<T> listar();

    T buscarPorId(int id) throws RegistroNaoEncontradoException;

    void atualizar(T objeto) throws RegistroNaoEncontradoException;

    void deletar(int id) throws RegistroNaoEncontradoException;
}
