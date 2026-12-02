package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Denuncia;

/**
 * Data Access Object para a entidade Denuncia.
 * Cobre UC16, UC25, UC26 e UC27.
 */
public class DenunciaDAO extends DAO<Denuncia> {

    public DenunciaDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Denuncia obj ) throws SQLException {
        String sql = """
            INSERT INTO denuncia (
                artigo_id, usuario_denunciante_id, motivo, categoria,
                detalhes, status, data_denuncia
            ) VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setInt( 1, obj.getArtigoId() );
            if ( obj.getUsuarioDenuncianteId() != null ) {
                stmt.setInt( 2, obj.getUsuarioDenuncianteId() );
            } else {
                stmt.setNull( 2, java.sql.Types.INTEGER );
            }
            stmt.setString( 3, obj.getMotivo() );
            stmt.setString( 4, obj.getCategoria() );
            stmt.setString( 5, obj.getDetalhes() );
            stmt.setString( 6, obj.getStatus() != null ? obj.getStatus() : "PENDENTE" );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Denuncia obj ) throws SQLException {
        String sql = """
            UPDATE denuncia SET
                motivo = ?,
                categoria = ?,
                detalhes = ?,
                status = ?
            WHERE id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getMotivo() );
            stmt.setString( 2, obj.getCategoria() );
            stmt.setString( 3, obj.getDetalhes() );
            stmt.setString( 4, obj.getStatus() );
            stmt.setInt( 5, obj.getId() );

            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Denuncia obj ) throws SQLException {
        String sql = "DELETE FROM denuncia WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Denuncia> listarTodos() throws SQLException {
        return listarPendentes();
    }

    public List<Denuncia> listarPendentes() throws SQLException {
        List<Denuncia> lista = new ArrayList<>();
        String sql = """
            SELECT d.*, a.titulo AS artigo_titulo, u.nome AS autor_nome
            FROM denuncia d
            INNER JOIN artigo a ON d.artigo_id = a.id
            INNER JOIN usuario u ON a.autor_id = u.id
            WHERE d.status = 'PENDENTE'
            ORDER BY d.data_denuncia DESC
            """;

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearDenuncia( rs ) );
            }
        }
        return lista;
    }

    @Override
    public Denuncia obterPorId( int id ) throws SQLException {
        String sql = """
            SELECT d.*, a.titulo AS artigo_titulo, u.nome AS autor_nome
            FROM denuncia d
            INNER JOIN artigo a ON d.artigo_id = a.id
            INNER JOIN usuario u ON a.autor_id = u.id
            WHERE d.id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearDenuncia( rs );
                }
            }
        }
        return null;
    }

    public void rejeitarDenuncia( int id ) throws SQLException {
        String sql = "UPDATE denuncia SET status = 'REJEITADA' WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    public void atenderDenuncia( int id ) throws SQLException {
        String sql = "UPDATE denuncia SET status = 'ATENDIDA' WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    private Denuncia mapearDenuncia( ResultSet rs ) throws SQLException {
        Denuncia d = new Denuncia();
        d.setId( rs.getInt( "id" ) );
        d.setArtigoId( rs.getInt( "artigo_id" ) );
        d.setUsuarioDenuncianteId( (Integer) rs.getObject( "usuario_denunciante_id" ) );
        d.setTitulo( rs.getString( "artigo_titulo" ) );
        d.setAutor( rs.getString( "autor_nome" ) );
        d.setMotivo( rs.getString( "motivo" ) );
        d.setCategoria( rs.getString( "categoria" ) );
        d.setDetalhes( rs.getString( "detalhes" ) );
        d.setStatus( rs.getString( "status" ) );
        d.setDataDenuncia( rs.getTimestamp( "data_denuncia" ) );
        d.setData( rs.getTimestamp( "data_denuncia" ).toLocalDateTime().toLocalDate().toString() );
        return d;
    }

}
