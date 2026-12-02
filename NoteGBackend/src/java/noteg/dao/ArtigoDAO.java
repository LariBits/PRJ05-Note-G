package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Artigo;
import noteg.entidades.Comentario;

/**
 * Data Access Object para a entidade Artigo.
 * Cobre UC13, UC14, UC15, UC18, UC19, UC20.
 */
public class ArtigoDAO extends DAO<Artigo> {

    public ArtigoDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Artigo obj ) throws SQLException {
        String sql = """
            INSERT INTO artigo (
                titulo, categoria, status, resumo, conteudo, citacao,
                tempo_leitura, curtidas, autor_id, data_publicacao
            ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP )
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setString( 1, obj.getTitulo() );
            stmt.setString( 2, obj.getCategoria() );
            stmt.setString( 3, obj.getStatus() != null ? obj.getStatus() : "Rascunho" );
            stmt.setString( 4, obj.getResumo() );
            stmt.setString( 5, obj.getConteudo() );
            stmt.setString( 6, obj.getCitacao() );
            stmt.setString( 7, obj.getTempoLeitura() != null ? obj.getTempoLeitura() : "5 minutos de leitura" );
            stmt.setInt( 8, obj.getCurtidas() );
            stmt.setInt( 9, obj.getAutorId() );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }

        if ( obj.getColaboradores() != null && !obj.getColaboradores().isEmpty() ) {
            salvarColaboradores( obj.getId(), obj.getColaboradores() );
        }
    }

    @Override
    public void atualizar( Artigo obj ) throws SQLException {
        String sql = """
            UPDATE artigo SET
                titulo = ?,
                categoria = ?,
                status = ?,
                resumo = ?,
                conteudo = ?,
                citacao = ?,
                tempo_leitura = ?
            WHERE id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getTitulo() );
            stmt.setString( 2, obj.getCategoria() );
            stmt.setString( 3, obj.getStatus() );
            stmt.setString( 4, obj.getResumo() );
            stmt.setString( 5, obj.getConteudo() );
            stmt.setString( 6, obj.getCitacao() );
            stmt.setString( 7, obj.getTempoLeitura() );
            stmt.setInt( 8, obj.getId() );

            stmt.executeUpdate();
        }

        // Atualiza colaboradores
        removerColaboradores( obj.getId() );
        if ( obj.getColaboradores() != null && !obj.getColaboradores().isEmpty() ) {
            salvarColaboradores( obj.getId(), obj.getColaboradores() );
        }
    }

    @Override
    public void excluir( Artigo obj ) throws SQLException {
        String sql = "DELETE FROM artigo WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    public void excluirPorId( int id ) throws SQLException {
        String sql = "DELETE FROM artigo WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Artigo> listarTodos() throws SQLException {
        List<Artigo> lista = new ArrayList<>();
        String sql = """
            SELECT a.*, u.nome AS autor_nome, u.cargo AS autor_cargo, u.avatar AS autor_avatar
            FROM artigo a
            INNER JOIN usuario u ON a.autor_id = u.id
            ORDER BY a.data_publicacao DESC
            """;

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                Artigo art = mapearArtigo( rs );
                art.setColaboradores( obterColaboradores( art.getId() ) );
                art.setComentarios( obterComentarios( art.getId() ) );
                lista.add( art );
            }
        }
        return lista;
    }

    @Override
    public Artigo obterPorId( int id ) throws SQLException {
        String sql = """
            SELECT a.*, u.nome AS autor_nome, u.cargo AS autor_cargo, u.avatar AS autor_avatar
            FROM artigo a
            INNER JOIN usuario u ON a.autor_id = u.id
            WHERE a.id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    Artigo art = mapearArtigo( rs );
                    art.setColaboradores( obterColaboradores( art.getId() ) );
                    art.setComentarios( obterComentarios( art.getId() ) );
                    return art;
                }
            }
        }
        return null;
    }

    public List<Artigo> obterPorAutor( int autorId ) throws SQLException {
        List<Artigo> lista = new ArrayList<>();
        String sql = """
            SELECT a.*, u.nome AS autor_nome, u.cargo AS autor_cargo, u.avatar AS autor_avatar
            FROM artigo a
            INNER JOIN usuario u ON a.autor_id = u.id
            WHERE a.autor_id = ?
            ORDER BY a.data_publicacao DESC
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, autorId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    Artigo art = mapearArtigo( rs );
                    art.setColaboradores( obterColaboradores( art.getId() ) );
                    art.setComentarios( obterComentarios( art.getId() ) );
                    lista.add( art );
                }
            }
        }
        return lista;
    }

    public List<Artigo> pesquisar( String termo, String categoria ) throws SQLException {
        List<Artigo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder( """
            SELECT a.*, u.nome AS autor_nome, u.cargo AS autor_cargo, u.avatar AS autor_avatar
            FROM artigo a
            INNER JOIN usuario u ON a.autor_id = u.id
            WHERE 1=1
            """ );

        List<Object> params = new ArrayList<>();

        if ( termo != null && !termo.trim().isEmpty() ) {
            sql.append( " AND (a.titulo LIKE ? OR a.resumo LIKE ? OR a.conteudo LIKE ? OR u.nome LIKE ?) " );
            String likeTerm = "%" + termo.trim() + "%";
            params.add( likeTerm );
            params.add( likeTerm );
            params.add( likeTerm );
            params.add( likeTerm );
        }

        if ( categoria != null && !categoria.trim().isEmpty() && !categoria.equalsIgnoreCase( "todos" ) ) {
            sql.append( " AND a.categoria = ? " );
            params.add( categoria.trim() );
        }

        sql.append( " ORDER BY a.data_publicacao DESC" );

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql.toString() ) ) {
            for ( int i = 0; i < params.size(); i++ ) {
                stmt.setObject( i + 1, params.get( i ) );
            }
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    Artigo art = mapearArtigo( rs );
                    art.setColaboradores( obterColaboradores( art.getId() ) );
                    art.setComentarios( obterComentarios( art.getId() ) );
                    lista.add( art );
                }
            }
        }
        return lista;
    }

    public boolean toggleCurtida( int artigoId, int usuarioId ) throws SQLException {
        String sqlVerifica = "SELECT 1 FROM artigo_curtida WHERE artigo_id = ? AND usuario_id = ?";
        boolean jaCurtiu = false;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sqlVerifica ) ) {
            stmt.setInt( 1, artigoId );
            stmt.setInt( 2, usuarioId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                jaCurtiu = rs.next();
            }
        }

        if ( jaCurtiu ) {
            // Remove curtida
            String sqlDel = "DELETE FROM artigo_curtida WHERE artigo_id = ? AND usuario_id = ?";
            try ( PreparedStatement stmt = getConnection().prepareStatement( sqlDel ) ) {
                stmt.setInt( 1, artigoId );
                stmt.setInt( 2, usuarioId );
                stmt.executeUpdate();
            }
            String sqlDec = "UPDATE artigo SET curtidas = GREATEST(0, curtidas - 1) WHERE id = ?";
            try ( PreparedStatement stmt = getConnection().prepareStatement( sqlDec ) ) {
                stmt.setInt( 1, artigoId );
                stmt.executeUpdate();
            }
            return false;
        } else {
            // Adiciona curtida
            String sqlIns = "INSERT INTO artigo_curtida (artigo_id, usuario_id) VALUES (?, ?)";
            try ( PreparedStatement stmt = getConnection().prepareStatement( sqlIns ) ) {
                stmt.setInt( 1, artigoId );
                stmt.setInt( 2, usuarioId );
                stmt.executeUpdate();
            }
            String sqlInc = "UPDATE artigo SET curtidas = curtidas + 1 WHERE id = ?";
            try ( PreparedStatement stmt = getConnection().prepareStatement( sqlInc ) ) {
                stmt.setInt( 1, artigoId );
                stmt.executeUpdate();
            }
            return true;
        }
    }

    public List<String> obterColaboradores( int artigoId ) throws SQLException {
        List<String> colabs = new ArrayList<>();
        String sql = "SELECT colaborador_nome FROM artigo_colaborador WHERE artigo_id = ? ORDER BY colaborador_nome";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, artigoId );
            try ( ResultSet rs = stmt.executeQuery() ) {
                while ( rs.next() ) {
                    colabs.add( rs.getString( "colaborador_nome" ) );
                }
            }
        }
        return colabs;
    }

    private void salvarColaboradores( int artigoId, List<String> colaboradores ) throws SQLException {
        String sql = "INSERT IGNORE INTO artigo_colaborador (artigo_id, colaborador_nome) VALUES (?, ?)";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            for ( String colab : colaboradores ) {
                if ( colab != null && !colab.trim().isEmpty() ) {
                    stmt.setInt( 1, artigoId );
                    stmt.setString( 2, colab.trim() );
                    stmt.addBatch();
                }
            }
            stmt.executeBatch();
        }
    }

    private void removerColaboradores( int artigoId ) throws SQLException {
        String sql = "DELETE FROM artigo_colaborador WHERE artigo_id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, artigoId );
            stmt.executeUpdate();
        }
    }

    public List<Comentario> obterComentarios( int artigoId ) throws SQLException {
        List<Comentario> comentarios = new ArrayList<>();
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
                    Comentario com = new Comentario();
                    com.setId( rs.getInt( "id" ) );
                    com.setArtigoId( rs.getInt( "artigo_id" ) );
                    com.setUsuarioId( rs.getInt( "usuario_id" ) );
                    com.setAutor( rs.getString( "autor_nome" ) );
                    com.setAvatar( rs.getString( "autor_avatar" ) );
                    com.setTexto( rs.getString( "texto" ) );
                    com.setDataComentario( rs.getTimestamp( "data_comentario" ) );
                    com.setTempo( "Há poucos momentos" );
                    comentarios.add( com );
                }
            }
        }
        return comentarios;
    }

    private Artigo mapearArtigo( ResultSet rs ) throws SQLException {
        Artigo a = new Artigo();
        a.setId( rs.getInt( "id" ) );
        a.setTitulo( rs.getString( "titulo" ) );
        a.setCategoria( rs.getString( "categoria" ) );
        a.setStatus( rs.getString( "status" ) );
        a.setResumo( rs.getString( "resumo" ) );
        a.setConteudo( rs.getString( "conteudo" ) );
        a.setCitacao( rs.getString( "citacao" ) );
        a.setTempoLeitura( rs.getString( "tempo_leitura" ) );
        a.setCurtidas( rs.getInt( "curtidas" ) );
        a.setDataPublicacao( rs.getTimestamp( "data_publicacao" ) );
        a.setAutorId( rs.getInt( "autor_id" ) );
        a.setAutor( rs.getString( "autor_nome" ) );
        a.setCargoAutor( rs.getString( "autor_cargo" ) );
        a.setAvatarAutor( rs.getString( "autor_avatar" ) );
        return a;
    }

}
