package noteg.testes;

import java.sql.Connection;
import java.sql.SQLException;
import noteg.jdbc.ConnectionFactory;

/**
 * Teste unitário de conectividade com o banco de dados MariaDB.
 *
 * @author Prof. Dr. David Buzatto
 */
public class TesteConnectionFactory {

    public static void main( String[] args ) {
        System.out.println( "Testando conexão com o banco de dados..." );
        try ( Connection conexao = ConnectionFactory.getConnection() ) {
            System.out.println( "Conexão com MariaDB estabelecida com sucesso!" );
            System.out.println( "Catálogo ativo: " + conexao.getCatalog() );
        } catch ( SQLException exc ) {
            System.err.println( "Erro ao tentar conectar ao banco:" );
            exc.printStackTrace();
        }
    }

}
