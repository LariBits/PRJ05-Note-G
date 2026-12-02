package noteg.servicos;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import noteg.dao.UsuarioDAO;
import noteg.entidades.Usuario;

/**
 * Camada de serviços para Usuários.
 *
 * @author Prof. Dr. David Buzatto
 */
public class UsuarioServices {

    public List<Usuario> getTodos() {
        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            return dao.listarTodos();
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Usuario getPorId( int id ) {
        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            return dao.obterPorId( id );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return null;
        }
    }

    public Usuario autenticar( String email, String senha ) {
        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            return dao.autenticar( email, senha );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return null;
        }
    }

    public List<Usuario> getBanidos() {
        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            return dao.listarBanidos();
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

}
