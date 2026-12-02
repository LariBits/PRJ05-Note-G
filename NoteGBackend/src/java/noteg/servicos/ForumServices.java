package noteg.servicos;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import noteg.dao.ForumDAO;
import noteg.entidades.Forum;

/**
 * Camada de serviços para Fóruns.
 *
 * @author Prof. Dr. David Buzatto
 */
public class ForumServices {

    public List<Forum> getTodos() {
        try ( ForumDAO dao = new ForumDAO() ) {
            return dao.listarTodos();
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Forum getPorId( int id ) {
        try ( ForumDAO dao = new ForumDAO() ) {
            return dao.obterPorId( id );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return null;
        }
    }

}
