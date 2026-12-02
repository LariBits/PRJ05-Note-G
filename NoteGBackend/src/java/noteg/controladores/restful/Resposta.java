package noteg.controladores.restful;

/**
 * Record padronizado para respostas dos web services RESTful.
 * Retorna sempre uma mensagem explicativa e o payload de dados (ou vazio).
 *
 * @author Prof. Dr. David Buzatto
 */
public record Resposta( String mensagem, Object dados ) {
}
