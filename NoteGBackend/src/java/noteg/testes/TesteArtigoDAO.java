package noteg.testes;

import java.sql.SQLException;
import java.util.List;
import noteg.dao.ArtigoDAO;
import noteg.entidades.Artigo;

/**
 * Teste unitário para ArtigoDAO.
 *
 * @author Prof. Dr. David Buzatto
 */
public class TesteArtigoDAO {

    public static void main( String[] args ) {
        System.out.println( "=== Testando ArtigoDAO ===" );
        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            List<Artigo> artigos = dao.listarTodos();
            System.out.println( "Total de artigos recuperados: " + artigos.size() );
            for ( Artigo a : artigos ) {
                System.out.println( " - [" + a.getId() + "] " + a.getTitulo() + " (Autor: " + a.getAutor() + ")" );
                System.out.println( "   Colaboradores: " + a.getColaboradores() );
                System.out.println( "   Comentários: " + a.getComentarios().size() );
            }
        } catch ( SQLException exc ) {
            exc.printStackTrace();
        }
    }

}
