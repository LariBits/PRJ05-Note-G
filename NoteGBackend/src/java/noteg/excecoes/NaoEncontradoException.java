package noteg.excecoes;

/**
 * Exceção lançada quando um recurso solicitado não é encontrado no banco.
 *
 * @author Prof. Dr. David Buzatto
 */
public class NaoEncontradoException extends Exception {

    public NaoEncontradoException( String message ) {
        super( message );
    }

    public NaoEncontradoException( String message, Throwable cause ) {
        super( message, cause );
    }

}
