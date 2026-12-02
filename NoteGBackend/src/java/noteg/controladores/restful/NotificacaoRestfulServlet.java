package noteg.controladores.restful;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import noteg.dao.NotificacaoDAO;
import noteg.entidades.Notificacao;

/**
 * Servlet RESTful para Notificações.
 * Cobre UC17 (Acessar Notificações).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "NotificacaoRestfulServlet", urlPatterns = { "/api/notificacoes/*" } )
public class NotificacaoRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String usuarioIdParam = request.getParameter( "usuarioId" );
        int usuarioId = usuarioIdParam != null ? Integer.parseInt( usuarioIdParam ) : 5; // Default Elsa

        String jsonResposta;
        int status;

        try ( NotificacaoDAO dao = new NotificacaoDAO() ) {
            List<Notificacao> lista = dao.listarPorUsuario( usuarioId );
            status = HttpServletResponse.SC_OK;
            jsonResposta = jsonb.toJson( lista );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao obter notificações.", exc.getMessage() ) );
        }

        response.setStatus( status );
        try ( PrintWriter out = response.getWriter() ) {
            out.write( jsonResposta );
        }
    }

    @Override
    protected void doPut( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( pathInfo == null || pathInfo.length() <= 1 ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID da notificação obrigatório.", "" ) );
        } else {
            try ( NotificacaoDAO dao = new NotificacaoDAO() ) {
                int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
                dao.marcarComoLida( id );
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Notificação marcada como lida.", "" ) );
            } catch ( NumberFormatException exc ) {
                status = HttpServletResponse.SC_BAD_REQUEST;
                jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
            } catch ( SQLException exc ) {
                status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
                jsonResposta = jsonb.toJson( new Resposta( "Erro ao atualizar notificação.", exc.getMessage() ) );
            }
        }

        response.setStatus( status );
        try ( PrintWriter out = response.getWriter() ) {
            out.write( jsonResposta );
        }
    }

}
