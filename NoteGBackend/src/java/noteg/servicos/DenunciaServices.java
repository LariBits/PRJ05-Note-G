package noteg.servicos;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import noteg.dao.DenunciaDAO;
import noteg.entidades.Denuncia;

/**
 * Camada de serviços para Denúncias e Moderação.
 *
 * @author Prof. Dr. David Buzatto
 */
public class DenunciaServices {

    public List<Denuncia> getPendentes() {
        try ( DenunciaDAO dao = new DenunciaDAO() ) {
            return dao.listarPendentes();
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Denuncia getPorId( int id ) {
        try ( DenunciaDAO dao = new DenunciaDAO() ) {
            return dao.obterPorId( id );
        } catch ( SQLException exc ) {
            exc.printStackTrace();
            return null;
        }
    }

}
