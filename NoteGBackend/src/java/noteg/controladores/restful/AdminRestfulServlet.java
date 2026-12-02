package noteg.controladores.restful;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import noteg.dao.ArtigoDAO;
import noteg.dao.DenunciaDAO;
import noteg.dao.UsuarioDAO;
import noteg.entidades.Artigo;
import noteg.entidades.Denuncia;
import noteg.entidades.Usuario;

/**
 * Servlet RESTful para Painel de Moderação Administrativa.
 * Cobre UC25 (Listar Denúncias), UC26 (Banir Usuários), UC27 (Rejeitar Denúncia),
 * UC28 (Visualizar Usuários Banidos), UC29 (Revogar Banimento / Desbanir).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "AdminRestfulServlet", urlPatterns = { "/api/admin/*" } )
public class AdminRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        try {

            if ( "/denuncias".equals( pathInfo ) || "/reports".equals( pathInfo ) ) {
                // UC25: Listar Denúncias Pendentes
                try ( DenunciaDAO dao = new DenunciaDAO() ) {
                    List<Denuncia> denuncias = dao.listarPendentes();
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( denuncias );
                }

            } else if ( "/banidos".equals( pathInfo ) || "/banned".equals( pathInfo ) ) {
                // UC28: Visualizar Usuários Banidos
                try ( UsuarioDAO dao = new UsuarioDAO() ) {
                    List<Usuario> banidos = dao.listarBanidos();
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( banidos );
                }

            } else {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Endpoint administrativo não encontrado.", "" ) );
            }

        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro no banco de dados.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
    }

    @Override
    protected void doPost( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( pathInfo == null ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "Ação requerida.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try {

            if ( pathInfo.startsWith( "/denuncias/" ) ) {
                String[] parts = pathInfo.substring( "/denuncias/".length() ).split( "/" );
                int denunciaId = Integer.parseInt( parts[0] );
                String acao = parts.length > 1 ? parts[1].toLowerCase() : "";

                try ( DenunciaDAO denDao = new DenunciaDAO();
                      UsuarioDAO usuDao = new UsuarioDAO();
                      ArtigoDAO artDao = new ArtigoDAO() ) {

                    Denuncia d = denDao.obterPorId( denunciaId );
                    if ( d == null ) {
                        status = HttpServletResponse.SC_NOT_FOUND;
                        jsonResposta = jsonb.toJson( new Resposta( "Denúncia não encontrada.", "" ) );
                    } else if ( "rejeitar".equals( acao ) ) {
                        // UC27: Rejeitar Denúncia
                        denDao.rejeitarDenuncia( denunciaId );
                        status = HttpServletResponse.SC_OK;
                        jsonResposta = jsonb.toJson( new Resposta( "Denúncia rejeitada com sucesso.", "" ) );

                    } else if ( "banir".equals( acao ) ) {
                        // UC26: Banir Usuário a partir de Denúncia
                        Artigo artigo = artDao.obterPorId( d.getArtigoId() );
                        if ( artigo != null ) {
                            usuDao.banirUsuario( artigo.getAutorId() );
                        }
                        denDao.atenderDenuncia( denunciaId );

                        status = HttpServletResponse.SC_OK;
                        jsonResposta = jsonb.toJson( new Resposta( "Autor banido e denúncia concluída com sucesso.", "" ) );

                    } else {
                        status = HttpServletResponse.SC_NOT_FOUND;
                        jsonResposta = jsonb.toJson( new Resposta( "Ação desconhecida sobre denúncia.", "" ) );
                    }
                }

            } else if ( pathInfo.startsWith( "/banidos/" ) ) {
                String[] parts = pathInfo.substring( "/banidos/".length() ).split( "/" );
                int usuarioId = Integer.parseInt( parts[0] );
                String acao = parts.length > 1 ? parts[1].toLowerCase() : "";

                if ( "desbanir".equals( acao ) || "unban".equals( acao ) ) {
                    // UC29: Revogar Banimento / Desbanir
                    try ( UsuarioDAO dao = new UsuarioDAO() ) {
                        dao.desbanirUsuario( usuarioId );
                        status = HttpServletResponse.SC_OK;
                        jsonResposta = jsonb.toJson( new Resposta( "Banimento revogado com sucesso. Usuário reativado.", "" ) );
                    }
                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Ação desconhecida para usuário banido.", "" ) );
                }

            } else if ( pathInfo.startsWith( "/banir/" ) ) {
                // UC26: Banir direto por ID de usuário
                int usuarioId = Integer.parseInt( pathInfo.substring( "/banir/".length() ) );
                try ( UsuarioDAO dao = new UsuarioDAO() ) {
                    dao.banirUsuario( usuarioId );
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Usuário banido com sucesso.", "" ) );
                }

            } else {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Ação administrativa não encontrada.", "" ) );
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro de moderação no banco de dados.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
    }

    private void enviarResposta( HttpServletResponse response, int status, String json ) throws IOException {
        response.setStatus( status );
        try ( PrintWriter out = response.getWriter() ) {
            out.write( json );
        }
    }

}
