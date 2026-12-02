package noteg.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import noteg.jdbc.ConnectionFactory;

/**
 * Classe abstrata base para todos os Data Access Objects (DAOs).
 * Implementa AutoCloseable para suportar try-with-resources.
 *
 * @param <Tipo> Tipo da entidade manipulada.
 * @author Prof. Dr. David Buzatto
 */
public abstract class DAO<Tipo> implements AutoCloseable {

    private Connection conexao;

    public DAO() throws SQLException {
        this.conexao = ConnectionFactory.getConnection();
    }

    public Connection getConnection() {
        return conexao;
    }

    @Override
    public void close() throws SQLException {
        if ( conexao != null && !conexao.isClosed() ) {
            conexao.close();
        }
    }

    public void fecharConexao() throws SQLException {
        close();
    }

    public abstract void salvar( Tipo obj ) throws SQLException;
    public abstract void atualizar( Tipo obj ) throws SQLException;
    public abstract void excluir( Tipo obj ) throws SQLException;

    public abstract List<Tipo> listarTodos() throws SQLException;
    public abstract Tipo obterPorId( int id ) throws SQLException;

}
