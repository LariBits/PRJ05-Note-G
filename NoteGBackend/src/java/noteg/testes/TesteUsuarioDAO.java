package noteg.testes;

import java.sql.SQLException;
import java.util.List;
import noteg.dao.UsuarioDAO;
import noteg.entidades.Usuario;

/**
 * Teste unitário para UsuarioDAO.
 *
 * @author Prof. Dr. David Buzatto
 */
public class TesteUsuarioDAO {

    public static void main( String[] args ) {
        System.out.println( "=== Testando UsuarioDAO ===" );
        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            List<Usuario> usuarios = dao.listarTodos();
            System.out.println( "Total de usuários cadastrados: " + usuarios.size() );
            for ( Usuario u : usuarios ) {
                System.out.println( " - [" + u.getId() + "] " + u.getNome() + " (" + u.getEmail() + ") - Papel: " + u.getPapel() + " - Status: " + u.getStatus() );
            }

            Usuario auth = dao.autenticar( "elsa.larson@noteg.com", "123456" );
            if ( auth != null ) {
                System.out.println( "Autenticação bem-sucedida para: " + auth.getNome() );
            } else {
                System.err.println( "Falha na autenticação!" );
            }
        } catch ( SQLException exc ) {
            exc.printStackTrace();
        }
    }

}
