package br.com.cmontenegro.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Abre a conexão com o banco. Os valores padrão são os do banco.sql.
// Para usar outro banco, defina as variáveis de ambiente, sem escrever a senha no código.
public class ConnectionFactory {

    private static final String URL =
            lerVariavel("BANCO_URL", "jdbc:postgresql://localhost:5432/vendas_online_2");
    private static final String USUARIO = lerVariavel("BANCO_USUARIO", "ebac");
    private static final String SENHA = lerVariavel("BANCO_SENHA", "ebac");

    private static Connection connection;

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USUARIO, SENHA);
        }
        return connection;
    }

    private static String lerVariavel(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor != null ? valor : padrao;
    }
}
