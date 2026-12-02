package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Forum;
import noteg.entidades.Topico;

/**
 * Data Access Object para a entidade Forum.
 * Cobre UC21, UC23 e UC24.
 */
public class ForumDAO extends DAO<Forum> {

    public ForumDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Forum obj ) throws SQLException {
        String sql = """
            INSERT INTO forum (nome, categoria, descricao, status, data_criacao)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setString( 1, obj.getNome() );
            stmt.setString( 2, obj.getCategoria() );
            stmt.setString( 3, obj.getDescricao() );
            stmt.setString( 4, obj.getStatus() != null ? obj.getStatus() : "Ativo" );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Forum obj ) throws SQLException {
        String sql = """
            UPDATE forum SET
                nome = ?,
                categoria = ?,
                descricao = ?,
                status = ?
            WHERE id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getNome() );
            stmt.setString( 2, obj.getCategoria() );
            stmt.setString( 3, obj.getDescricao() );
            stmt.setString( 4, obj.getStatus() );
            stmt.setInt( 5, obj.getId() );

            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Forum obj ) throws SQLException {
        String sql = "DELETE FROM forum WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Forum> listarTodos() throws SQLException {
        List<Forum> lista = new ArrayList<>();
        String sql = """
            SELECT f.*, COUNT(t.id) AS topicos_count
            FROM forum f
            LEFT JOIN topico t ON f.id = t.forum_id
            GROUP BY f.id
            ORDER BY f.id ASC
            """;

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                Forum f = mapearForum( rs );
                f.setTopicos( obterTopicos( f.getId() ) );
                lista.add( f );
            }
        }
        return lista;
    }

    @Override
    public Forum obterPorId( int id ) throws SQLException {
        String sql = """
            SELECT f.*, COUNT(t.id) AS topicos_count
            FROM forum f
            LEFT JOIN topico t ON f.id = t.forum_id
            WHERE f.id = ?
            GROUP BY f.id
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    Forum f = mapearForum( rs );
                    f.setTopicos( obterTopicos( f.getId() ) );
                    return f;
                }
            }
        }
        return null;
    }

    public void alterarStatus( int id, String novoStatus ) throws SQLException {
        String sql = "UPDATE forum SET status = ? WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, novoStatus );
            stmt.setInt( 2, id );
            stmt.executeUpdate();
        }
    }

    public List<Topico> obterTopicos( int forumId ) throws SQLException {
        List<Topico> topicos = new ArrayList<>();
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
                    topicos.add( t );
                }
            }
        }
        return topicos;
    }

    private Forum mapearForum( ResultSet rs ) throws SQLException {
        Forum f = new Forum();
        f.setId( rs.getInt( "id" ) );
        f.setNome( rs.getString( "nome" ) );
        f.setCategoria( rs.getString( "categoria" ) );
        f.setDescricao( rs.getString( "descricao" ) );
        f.setStatus( rs.getString( "status" ) );
        f.setTopicosCount( rs.getInt( "topicos_count" ) );
        f.setDataCriacao( rs.getTimestamp( "data_criacao" ) );
        return f;
    }

}
