package br.edu.poo.m0041.config;

import br.edu.poo.m0041.exception.DaoException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Cria o banco e as tabelas automaticamente (se ainda não existirem). */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void inicializar() {
        ConexaoBanco conexao = ConexaoBanco.getInstancia();
        try {
            try (Connection c = conexao.abrirSemBanco(); Statement st = c.createStatement()) {
                st.execute("CREATE DATABASE IF NOT EXISTS `" + conexao.getNomeBanco()
                        + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
            try (Connection c = conexao.abrir(); Statement st = c.createStatement()) {
                st.execute("""
                        CREATE TABLE IF NOT EXISTS professor (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            nome VARCHAR(100) NOT NULL,
                            cpf CHAR(11) NOT NULL UNIQUE,
                            email VARCHAR(120) NOT NULL,
                            telefone VARCHAR(11) NOT NULL,
                            idioma_principal VARCHAR(30) NOT NULL,
                            cep CHAR(8) NOT NULL,
                            logradouro VARCHAR(150) NOT NULL,
                            numero VARCHAR(10) NOT NULL,
                            bairro VARCHAR(100) NOT NULL,
                            cidade VARCHAR(100) NOT NULL,
                            uf CHAR(2) NOT NULL
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                        """);
                st.execute("""
                        CREATE TABLE IF NOT EXISTS turma (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            nome VARCHAR(80) NOT NULL,
                            idioma VARCHAR(30) NOT NULL,
                            nivel VARCHAR(20) NOT NULL,
                            capacidade INT NOT NULL,
                            valor_base DECIMAL(10,2) NOT NULL,
                            tipo VARCHAR(10) NOT NULL,
                            sala VARCHAR(30) NULL,
                            taxa_material DECIMAL(10,2) NULL,
                            plataforma VARCHAR(40) NULL,
                            link_aula VARCHAR(200) NULL,
                            professor_id INT NOT NULL,
                            CONSTRAINT fk_turma_professor FOREIGN KEY (professor_id) REFERENCES professor(id)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                        """);
            }
        } catch (SQLException e) {
            throw new DaoException("Falha ao conectar/preparar o banco: " + e.getMessage()
                    + "\nVerifique se o MySQL está ligado e se o usuário do .env (DB_USER) existe e está sem senha.", e);
        }
    }
}
