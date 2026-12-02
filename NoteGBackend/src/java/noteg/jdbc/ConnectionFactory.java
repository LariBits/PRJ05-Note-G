package noteg.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões com o banco de dados MariaDB.
 * Padrão Factory conforme ensinado por Prof. Dr. David Buzatto.
 */
public class ConnectionFactory {

    private static final String DRIVER = "org.mariadb.jdbc.Driver";

    static {
        try {
            Class.forName( DRIVER );
        } catch ( ClassNotFoundException exc ) {
            throw new RuntimeException( "Driver MariaDB não encontrado no classpath: " + DRIVER, exc );
        }
    }

    /**
     * Obtém uma nova conexão com o banco de dados.
     * Tenta os parâmetros configurados e possui fallback para ambientes de desenvolvimento locais.
     *
     * @return Conexão JDBC ativa.
     * @throws SQLException Se não for possível estabelecer conexão.
     */
    public static Connection getConnection() throws SQLException {
        String dbUrl = System.getProperty( "db.url", System.getenv().getOrDefault( "DB_URL", "jdbc:mariadb://localhost:3306/test_noteg" ) );
        String dbUser = System.getProperty( "db.user", System.getenv().getOrDefault( "DB_USER", "feer" ) );
        String dbPassword = System.getProperty( "db.password", System.getenv().getOrDefault( "DB_PASSWORD", "" ) );

        try {
            return DriverManager.getConnection( dbUrl, dbUser, dbPassword );
        } catch ( SQLException exc1 ) {
            // Fallback 1: Tenta usuário root sem senha (padrão XAMPP / LAMPP)
            try {
                return DriverManager.getConnection( "jdbc:mariadb://localhost:3306/test_noteg", "root", "" );
            } catch ( SQLException exc2 ) {
                // Fallback 2: Tenta banco noteg_db com root
                try {
                    return DriverManager.getConnection( "jdbc:mariadb://localhost:3306/noteg_db", "root", "" );
                } catch ( SQLException exc3 ) {
                    // Fallback 3: Tenta banco noteg_db com feer
                    try {
                        return DriverManager.getConnection( "jdbc:mariadb://localhost:3306/noteg_db", "feer", "" );
                    } catch ( SQLException exc4 ) {
                        throw exc1; // Relança a exceção original com contexto
                    }
                }
            }
        }
    }

}
