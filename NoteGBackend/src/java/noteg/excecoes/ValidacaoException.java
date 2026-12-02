package noteg.excecoes;

/**
 * Exceção lançada quando ocorre violação de regras de validação.
 *
 * @author Prof. Dr. David Buzatto
 */
public class ValidacaoException extends Exception {

    public ValidacaoException( String message ) {
        super( message );
    }

    public ValidacaoException( String message, Throwable cause ) {
        super( message, cause );
    }

}
