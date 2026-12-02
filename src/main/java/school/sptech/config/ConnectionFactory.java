package school.sptech.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões JDBC com o banco de dados MySQL.
 * Permite sobrescrever URL, usuário e senha via variáveis de ambiente (DB_URL, DB_USER, DB_PASSWORD).
 */
public final class ConnectionFactory {

    public static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/energeticos_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    public static final String DEFAULT_USER = "root";
    public static final String DEFAULT_PASSWORD = "";

    private ConnectionFactory() {
    }

    /**
     * Abre e retorna uma nova conexão JDBC pronta para uso com try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        String url = obterConfiguracao("DB_URL", DEFAULT_URL);
        String user = obterConfiguracao("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : DEFAULT_PASSWORD;

        return DriverManager.getConnection(url, user, password);
    }

    private static String obterConfiguracao(String envVar, String padrao) {
        String valor = System.getenv(envVar);
        return (valor != null && !valor.isBlank()) ? valor.trim() : padrao;
    }
}
