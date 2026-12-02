package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Comentario;

/**
 * Data Access Object para Comentários em Artigos.
 * Cobre UC14 e UC15.
 */
public class ComentarioDAO extends DAO<Comentario> {

    public ComentarioDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Comentario obj ) throws SQLException {
        String sql = """
            INSERT INTO comentario (artigo_id, usuario_id, texto, data_comentario)
            VALUES (?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setInt( 1, obj.getArtigoId() );
            stmt.setInt( 2, obj.getUsuarioId() );
            stmt.setString( 3, obj.getTexto() );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Comentario obj ) throws SQLException {
        String sql = "UPDATE comentario SET texto = ? WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getTexto() );
            stmt.setInt( 2, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Comentario obj ) throws SQLException {
        String sql = "DELETE FROM comentario WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Comentario> listarTodos() throws SQLException {
        List<Comentario> lista = new ArrayList<>();
        String sql = """
            SELECT c.*, u.nome AS autor_nome, u.avatar AS autor_avatar
            FROM comentario c
            INNER JOIN usuario u ON c.usuario_id = u.id
            ORDER BY c.data_comentario DESC
            """;

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearComentario( rs ) );
            }
        }
        return lista;
    }

    @Override
    public Comentario obterPorId( int id ) throws SQLException {
        String sql = """
            SELECT c.*, u.nome AS autor_nome, u.avatar AS autor_avatar
            FROM comentario c
            INNER JOIN usuario u ON c.usuario_id = u.id
            WHERE c.id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearComentario( rs );
                }
            }
        }
        return null;
    }

    public List<Comentario> listarPorArtigo( int artigoId ) throws SQLException {
        List<Comentario> lista = new ArrayList<>();
        String sql = """
            SELECT c.*, u.nome AS autor_nome, u.avatar AS autor_avatar
            FROM comentario c
            INNER JOIN usuario u ON c.usuario_id = u.id
            WHERE c.artigo_id = ?
            ORDER BY c.data_comentario DESC
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, artigoId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    lista.add( mapearComentario( rs ) );
                }
            }
        }
        return lista;
    }

    private Comentario mapearComentario( ResultSet rs ) throws SQLException {
        Comentario c = new Comentario();
        c.setId( rs.getInt( "id" ) );
        c.setArtigoId( rs.getInt( "artigo_id" ) );
        c.setUsuarioId( rs.getInt( "usuario_id" ) );
        c.setAutor( rs.getString( "autor_nome" ) );
        c.setAvatar( rs.getString( "autor_avatar" ) );
        c.setTexto( rs.getString( "texto" ) );
        c.setDataComentario( rs.getTimestamp( "data_comentario" ) );
        c.setTempo( "Recentemente" );
        return c;
    }

}
