package br.edu.poo.m0041.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Padrão SINGLETON: existe uma única instância guardando a configuração do banco.
 * Cada operação abre sua própria Connection e a fecha com try-with-resources.
 */
public final class ConexaoBanco {

    private static ConexaoBanco instancia;

    private static final String PARAMETROS =
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";

    /** O projeto não usa senha: o MySQL é acessado apenas com o usuário. */
    private static final String SEM_SENHA = "";

    private final String urlServidor;
    private final String urlBanco;
    private final String usuario;
    private final String nomeBanco;

    private ConexaoBanco() {
        String host = Env.get("DB_HOST", "localhost");
        String porta = Env.get("DB_PORT", "3306");
        this.nomeBanco = Env.get("DB_NAME");
        this.usuario = Env.get("DB_USER");

        if (!nomeBanco.matches("[A-Za-z0-9_]+")) {
            throw new IllegalStateException("DB_NAME deve conter apenas letras, números e underline.");
        }
        this.urlServidor = "jdbc:mysql://" + host + ":" + porta + "/?" + PARAMETROS;
        this.urlBanco = "jdbc:mysql://" + host + ":" + porta + "/" + nomeBanco + "?" + PARAMETROS;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Driver do MySQL não encontrado. Execute o projeto com: mvn compile exec:java", e);
        }
    }

    public static synchronized ConexaoBanco getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoBanco();
        }
        return instancia;
    }

    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(urlBanco, usuario, SEM_SENHA);
    }

    public Connection abrirSemBanco() throws SQLException {
        return DriverManager.getConnection(urlServidor, usuario, SEM_SENHA);
    }

    public String getNomeBanco() {
        return nomeBanco;
    }
}
