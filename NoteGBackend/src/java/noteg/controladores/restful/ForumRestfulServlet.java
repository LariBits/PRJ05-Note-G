package noteg.controladores.restful;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Map;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import noteg.dao.ForumDAO;
import noteg.dao.TopicoDAO;
import noteg.entidades.Forum;
import noteg.entidades.Topico;
import noteg.utils.Utils;

/**
 * Servlet RESTful para Gestão de Fóruns e Tópicos.
 * Cobre UC21 (Gerenciar Fóruns), UC22 (Criar Tópico), UC23 (Editar Fórum), UC24 (Fechar Fórum).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "ForumRestfulServlet", urlPatterns = { "/api/foruns/*" } )
public class ForumRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        try ( ForumDAO dao = new ForumDAO() ) {

            if ( pathInfo == null || pathInfo.equals( "/" ) ) {
                // UC21: Listar todos os fóruns
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( dao.listarTodos() );

            } else {
                int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
                Forum forum = dao.obterPorId( id );
                if ( forum != null ) {
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( forum );
                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Fórum não encontrado.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao consultar fórum(s).", exc.getMessage() ) );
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

        try {

            if ( pathInfo == null || pathInfo.equals( "/" ) ) {
                // Criar novo Fórum
                try ( ForumDAO dao = new ForumDAO() ) {
                    Forum novoForum = jsonb.fromJson( Utils.obterDados( request ), Forum.class );
                    if ( novoForum == null || novoForum.getNome() == null || novoForum.getNome().trim().isEmpty() ) {
                        status = HttpServletResponse.SC_BAD_REQUEST;
                        jsonResposta = jsonb.toJson( new Resposta( "O nome do fórum é obrigatório.", "" ) );
                    } else {
                        dao.salvar( novoForum );
                        status = HttpServletResponse.SC_CREATED;
                        response.setHeader( "Location", "/api/foruns/" + novoForum.getId() );
                        jsonResposta = jsonb.toJson( new Resposta( "Fórum criado com sucesso!", novoForum ) );
                    }
                }

            } else {
                String[] parts = pathInfo.substring( 1 ).split( "/" );
                int id = Integer.parseInt( parts[0] );
                String sub = parts.length > 1 ? parts[1].toLowerCase() : "";

                if ( "topicos".equals( sub ) ) {
                    // UC22: Criar tópico em fórum
                    try ( TopicoDAO topicoDao = new TopicoDAO();
                          ForumDAO forumDao = new ForumDAO() ) {

                        Forum f = forumDao.obterPorId( id );
                        if ( f == null ) {
                            status = HttpServletResponse.SC_NOT_FOUND;
                            jsonResposta = jsonb.toJson( new Resposta( "Fórum não encontrado.", "" ) );
                        } else if ( "Inativo".equalsIgnoreCase( f.getStatus() ) ) {
                            // CA08: Fórum fechado para novos tópicos
                            status = HttpServletResponse.SC_FORBIDDEN;
                            jsonResposta = jsonb.toJson( new Resposta( "Este fórum está fechado/inativo para novas publicações.", "" ) );
                        } else {
                            Topico novoTopico = jsonb.fromJson( Utils.obterDados( request ), Topico.class );
                            if ( novoTopico == null || novoTopico.getTitulo() == null || novoTopico.getTitulo().trim().isEmpty() ||
                                 novoTopico.getMensagem() == null || novoTopico.getMensagem().trim().isEmpty() ) {
                                status = HttpServletResponse.SC_BAD_REQUEST;
                                jsonResposta = jsonb.toJson( new Resposta( "Título e mensagem do tópico são obrigatórios.", "" ) );
                            } else {
                                novoTopico.setForumId( id );
                                if ( novoTopico.getUsuarioId() <= 0 ) {
                                    novoTopico.setUsuarioId( 5 ); // Default Elsa
                                }
                                topicoDao.salvar( novoTopico );
                                Topico salvo = topicoDao.obterPorId( novoTopico.getId() );

                                status = HttpServletResponse.SC_CREATED;
                                jsonResposta = jsonb.toJson( new Resposta( "Tópico publicado com sucesso!", salvo ) );
                            }
                        }
                    }

                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Sub-recurso desconhecido.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao processar requisição de fórum.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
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
            jsonResposta = jsonb.toJson( new Resposta( "ID do fórum obrigatório na URL.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try ( ForumDAO dao = new ForumDAO() ) {
            String[] parts = pathInfo.substring( 1 ).split( "/" );
            int id = Integer.parseInt( parts[0] );
            String sub = parts.length > 1 ? parts[1].toLowerCase() : "";

            Forum f = dao.obterPorId( id );
            if ( f == null ) {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Fórum não encontrado.", "" ) );
            } else if ( "status".equals( sub ) ) {
                // UC24: Fechar ou Reabrir Fórum
                Map<?, ?> dados = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String novoStatus = dados != null && dados.get( "status" ) != null ? dados.get( "status" ).toString() : "Inativo";
                dao.alterarStatus( id, novoStatus );
                f.setStatus( novoStatus );

                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Status do fórum alterado para " + novoStatus, f ) );

            } else {
                // UC23: Editar Fórum
                Forum dadosNovos = jsonb.fromJson( Utils.obterDados( request ), Forum.class );
                if ( dadosNovos != null ) {
                    if ( dadosNovos.getNome() != null ) f.setNome( dadosNovos.getNome() );
                    if ( dadosNovos.getCategoria() != null ) f.setCategoria( dadosNovos.getCategoria() );
                    if ( dadosNovos.getDescricao() != null ) f.setDescricao( dadosNovos.getDescricao() );
                    if ( dadosNovos.getStatus() != null ) f.setStatus( dadosNovos.getStatus() );

                    dao.atualizar( f );
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Fórum atualizado com sucesso!", f ) );
                } else {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Dados para atualização ausentes.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao atualizar fórum.", exc.getMessage() ) );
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
