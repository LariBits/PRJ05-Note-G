package noteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import noteg.entidades.Usuario;

/**
 * Data Access Object para a entidade Usuario.
 * Cobre operações de autenticação, perfil, documentação, candidatura e moderação.
 */
public class UsuarioDAO extends DAO<Usuario> {

    public UsuarioDAO() throws SQLException {
        super();
    }

    @Override
    public void salvar( Usuario obj ) throws SQLException {
        String sql = """
            INSERT INTO usuario (
                nome, email, senha, papel, status, cpf, endereco,
                documento_identidade, link_curriculo, area_especialidade,
                cargo, avatar
            ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? )
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) ) {
            stmt.setString( 1, obj.getNome() );
            stmt.setString( 2, obj.getEmail() );
            stmt.setString( 3, obj.getSenha() );
            stmt.setString( 4, obj.getPapel() != null ? obj.getPapel() : "NAO_CIENTISTA" );
            stmt.setString( 5, obj.getStatus() != null ? obj.getStatus() : "ATIVO" );
            stmt.setString( 6, obj.getCpf() );
            stmt.setString( 7, obj.getEndereco() );
            stmt.setString( 8, obj.getDocumentoIdentidade() );
            stmt.setString( 9, obj.getLinkCurriculo() );
            stmt.setString( 10, obj.getAreaEspecialidade() );
            stmt.setString( 11, obj.getCargo() != null ? obj.getCargo() : "Usuário Comum" );
            stmt.setString( 12, obj.getAvatar() != null ? obj.getAvatar() : "assets/images/faces/face1.jpg" );

            stmt.executeUpdate();

            try ( ResultSet rs = stmt.getGeneratedKeys() ) {
                if ( rs.next() ) {
                    obj.setId( rs.getInt( 1 ) );
                }
            }
        }
    }

    @Override
    public void atualizar( Usuario obj ) throws SQLException {
        String sql = """
            UPDATE usuario SET
                nome = ?,
                email = ?,
                senha = CASE WHEN ? IS NOT NULL AND ? != '' THEN ? ELSE senha END,
                cpf = ?,
                endereco = ?,
                documento_identidade = ?,
                link_curriculo = ?,
                area_especialidade = ?,
                cargo = ?,
                avatar = ?
            WHERE id = ?
            """;

        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, obj.getNome() );
            stmt.setString( 2, obj.getEmail() );
            stmt.setString( 3, obj.getSenha() );
            stmt.setString( 4, obj.getSenha() );
            stmt.setString( 5, obj.getSenha() );
            stmt.setString( 6, obj.getCpf() );
            stmt.setString( 7, obj.getEndereco() );
            stmt.setString( 8, obj.getDocumentoIdentidade() );
            stmt.setString( 9, obj.getLinkCurriculo() );
            stmt.setString( 10, obj.getAreaEspecialidade() );
            stmt.setString( 11, obj.getCargo() );
            stmt.setString( 12, obj.getAvatar() );
            stmt.setInt( 13, obj.getId() );

            stmt.executeUpdate();
        }
    }

    @Override
    public void excluir( Usuario obj ) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, obj.getId() );
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario ORDER BY nome";

        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearUsuario( rs ) );
            }
        }
        return lista;
    }

    @Override
    public Usuario obterPorId( int id ) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearUsuario( rs );
                }
            }
        }
        return null;
    }

    public Usuario obterPorEmail( String email ) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE email = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, email );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearUsuario( rs );
                }
            }
        }
        return null;
    }

    public Usuario autenticar( String email, String senha ) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE email = ? AND senha = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, email );
            stmt.setString( 2, senha );
            try ( ResultSet rs = stmt.executeQuery() ) {
                if ( rs.next() ) {
                    return mapearUsuario( rs );
                }
            }
        }
        return null;
    }

    public List<Usuario> listarBanidos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario WHERE status = 'BANIDO' ORDER BY data_banimento DESC";
        try ( Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery( sql ) ) {
            while ( rs.next() ) {
                lista.add( mapearUsuario( rs ) );
            }
        }
        return lista;
    }

    public void banirUsuario( int id ) throws SQLException {
        String sql = "UPDATE usuario SET status = 'BANIDO', data_banimento = CURRENT_TIMESTAMP WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    public void desbanirUsuario( int id ) throws SQLException {
        String sql = "UPDATE usuario SET status = 'ATIVO', data_banimento = NULL WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setInt( 1, id );
            stmt.executeUpdate();
        }
    }

    public void atualizarDocumentacao( int id, String cpf, String endereco, String documento ) throws SQLException {
        String sql = "UPDATE usuario SET cpf = ?, endereco = ?, documento_identidade = ? WHERE id = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, cpf );
            stmt.setString( 2, endereco );
            stmt.setString( 3, documento );
            stmt.setInt( 4, id );
            stmt.executeUpdate();
        }
    }

    public void candidaturaCientista( int id, String linkCurriculo, String area ) throws SQLException {
        String sql = """
            UPDATE usuario SET
                link_curriculo = ?,
                area_especialidade = ?,
                papel = 'CIENTISTA',
                cargo = 'Cientista Credenciado'
            WHERE id = ?
            """;
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, linkCurriculo );
            stmt.setString( 2, area );
            stmt.setInt( 3, id );
            stmt.executeUpdate();
        }
    }

    public void salvarTokenRecuperacao( String email, String token ) throws SQLException {
        String sql = "UPDATE usuario SET token_recuperacao = ? WHERE email = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, token );
            stmt.setString( 2, email );
            stmt.executeUpdate();
        }
    }

    public boolean redefinirSenhaComToken( String email, String token, String novaSenha ) throws SQLException {
        String sql = "UPDATE usuario SET senha = ?, token_recuperacao = NULL WHERE email = ? AND token_recuperacao = ?";
        try ( PreparedStatement stmt = getConnection().prepareStatement( sql ) ) {
            stmt.setString( 1, novaSenha );
            stmt.setString( 2, email );
            stmt.setString( 3, token );
            return stmt.executeUpdate() > 0;
        }
    }

    private Usuario mapearUsuario( ResultSet rs ) throws SQLException {
        Usuario u = new Usuario();
        u.setId( rs.getInt( "id" ) );
        u.setNome( rs.getString( "nome" ) );
        u.setEmail( rs.getString( "email" ) );
        u.setSenha( rs.getString( "senha" ) );
        u.setPapel( rs.getString( "papel" ) );
        u.setStatus( rs.getString( "status" ) );
        u.setCpf( rs.getString( "cpf" ) );
        u.setEndereco( rs.getString( "endereco" ) );
        u.setDocumentoIdentidade( rs.getString( "documento_identidade" ) );
        u.setLinkCurriculo( rs.getString( "link_curriculo" ) );
        u.setAreaEspecialidade( rs.getString( "area_especialidade" ) );
        u.setCargo( rs.getString( "cargo" ) );
        u.setAvatar( rs.getString( "avatar" ) );
        u.setDataCadastro( rs.getTimestamp( "data_cadastro" ) );
        u.setDataBanimento( rs.getTimestamp( "data_banimento" ) );
        u.setTokenRecuperacao( rs.getString( "token_recuperacao" ) );
        return u;
    }

}
