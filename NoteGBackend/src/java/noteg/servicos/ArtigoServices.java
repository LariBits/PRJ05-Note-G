package noteg.servicos;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import noteg.dao.ArtigoDAO;
import noteg.entidades.Artigo;

/**
 * Camada de serviços para Artigos.
 *
 * @author Prof. Dr. David Buzatto
 */
public class ArtigoServices {

    public List<Artigo> getTodos() {
        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            return dao.listarTodos();
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Artigo getPorId( int id ) {
        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            return dao.obterPorId( id );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return null;
        }
    }

    public List<Artigo> pesquisar( String termo, String categoria ) {
        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            return dao.pesquisar( termo, categoria );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

}
