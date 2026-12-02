package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Notificacao;

/**
 * Data Access Object para a entidade Notificacao.
 * Cobre UC17.
 */
public class NotificacaoDAO extends DAO<Notificacao> {

    public NotificacaoDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Notificacao obj ) throws SQLException {
        String sql = """
            INSERT INTO notificacao (usuario_id, titulo, mensagem, lida, data_envio)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setInt( 1, obj.getUsuarioId() );
            stmt.setString( 2, obj.getTitulo() );
            stmt.setString( 3, obj.getMensagem() );
            stmt.setBoolean( 4, obj.isLida() );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Notificacao obj ) throws SQLException {
        String sql = "UPDATE notificacao SET titulo = ?, mensagem = ?, lida = ? WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getTitulo() );
            stmt.setString( 2, obj.getMensagem() );
            stmt.setBoolean( 3, obj.isLida() );
            stmt.setInt( 4, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Notificacao obj ) throws SQLException {
        String sql = "DELETE FROM notificacao WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Notificacao> listarTodos() throws SQLException {
        List<Notificacao> lista = new ArrayList<>();
        String sql = "SELECT * FROM notificacao ORDER BY data_envio DESC";
        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearNotificacao( rs ) );
            }
        }
        return lista;
    }

    @Override
    public Notificacao obterPorId( int id ) throws SQLException {
        String sql = "SELECT * FROM notificacao WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearNotificacao( rs );
                }
            }
        }
        return null;
    }

    public List<Notificacao> listarPorUsuario( int usuarioId ) throws SQLException {
        List<Notificacao> lista = new ArrayList<>();
        String sql = "SELECT * FROM notificacao WHERE usuario_id = ? ORDER BY data_envio DESC";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, usuarioId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    lista.add( mapearNotificacao( rs ) );
                }
            }
        }
        return lista;
    }

    public void marcarComoLida( int id ) throws SQLException {
        String sql = "UPDATE notificacao SET lida = TRUE WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    private Notificacao mapearNotificacao( ResultSet rs ) throws SQLException {
        Notificacao n = new Notificacao();
        n.setId( rs.getInt( "id" ) );
        n.setUsuarioId( rs.getInt( "usuario_id" ) );
        n.setTitulo( rs.getString( "titulo" ) );
        n.setMensagem( rs.getString( "mensagem" ) );
        n.setLida( rs.getBoolean( "lida" ) );
        n.setDataEnvio( rs.getTimestamp( "data_envio" ) );
        return n;
    }

}
