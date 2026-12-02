package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Topico;

/**
 * Data Access Object para a entidade Topico.
 * Cobre UC21 e UC22.
 */
public class TopicoDAO extends DAO<Topico> {

    public TopicoDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Topico obj ) throws SQLException {
        String sql = """
            INSERT INTO topico (forum_id, usuario_id, titulo, mensagem, data_criacao)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setInt( 1, obj.getForumId() );
            stmt.setInt( 2, obj.getUsuarioId() );
            stmt.setString( 3, obj.getTitulo() );
            stmt.setString( 4, obj.getMensagem() );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Topico obj ) throws SQLException {
        String sql = "UPDATE topico SET titulo = ?, mensagem = ? WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getTitulo() );
            stmt.setString( 2, obj.getMensagem() );
            stmt.setInt( 3, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Topico obj ) throws SQLException {
        String sql = "DELETE FROM topico WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Topico> listarTodos() throws SQLException {
        List<Topico> lista = new ArrayList<>();
        String sql = """
            SELECT t.*, u.nome AS autor_nome
            FROM topico t
            INNER JOIN usuario u ON t.usuario_id = u.id
            ORDER BY t.data_criacao DESC
            """;

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearTopico( rs ) );
            }
        }
        return lista;
    }

    @Override
    public Topico obterPorId( int id ) throws SQLException {
        String sql = """
            SELECT t.*, u.nome AS autor_nome
            FROM topico t
            INNER JOIN usuario u ON t.usuario_id = u.id
            WHERE t.id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearTopico( rs );
                }
            }
        }
        return null;
    }

    public List<Topico> listarPorForum( int forumId ) throws SQLException {
        List<Topico> lista = new ArrayList<>();
        String sql = """
            SELECT t.*, u.nome AS autor_nome
            FROM topico t
            INNER JOIN usuario u ON t.usuario_id = u.id
            WHERE t.forum_id = ?
            ORDER BY t.data_criacao DESC
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, forumId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    lista.add( mapearTopico( rs ) );
                }
            }
        }
        return lista;
    }

    private Topico mapearTopico( ResultSet rs ) throws SQLException {
        Topico t = new Topico();
        t.setId( rs.getInt( "id" ) );
        t.setForumId( rs.getInt( "forum_id" ) );
        t.setUsuarioId( rs.getInt( "usuario_id" ) );
        t.setTitulo( rs.getString( "titulo" ) );
        t.setMensagem( rs.getString( "mensagem" ) );
        t.setAutor( rs.getString( "autor_nome" ) );
        t.setDataCriacao( rs.getTimestamp( "data_criacao" ) );
        t.setData( "Hoje às " + rs.getTimestamp( "data_criacao" ).toLocalDateTime().toLocalTime().toString().substring( 0, 5 ) );
        t.setRespostas( 0 );
        return t;
    }

}
