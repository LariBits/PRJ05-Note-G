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
import noteg.dao.UsuarioDAO;
import noteg.entidades.Usuario;
import noteg.utils.Utils;

/**
 * Servlet RESTful para Perfil e Gestão de Contas de Usuário.
 * Cobre UC08 (Gestão de Perfil), UC09 (Alterar Dados), UC10 (Atualizar Documentação),
 * UC11 (Candidatura a Cientista), UC12 (Excluir Conta).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "UsuarioRestfulServlet", urlPatterns = { "/api/usuarios/*" } )
public class UsuarioRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            if ( pathInfo == null || pathInfo.length() <= 1 ) {
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( dao.listarTodos() );
            } else {
                int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
                Usuario usuario = dao.obterPorId( id );
                if ( usuario != null ) {
                    usuario.setSenha( null ); // Nunca expor a senha
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( usuario );
                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Usuário não encontrado.", "" ) );
                }
            }
        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID de usuário inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao consultar usuário.", exc.getMessage() ) );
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
            jsonResposta = jsonb.toJson( new Resposta( "ID de usuário obrigatório na URL.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            String[] parts = pathInfo.substring( 1 ).split( "/" );
            int id = Integer.parseInt( parts[0] );
            Usuario usuarioExistente = dao.obterPorId( id );

            if ( usuarioExistente == null ) {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Usuário não encontrado.", "" ) );
            } else if ( parts.length > 1 && "documentacao".equalsIgnoreCase( parts[1] ) ) {
                // UC10: Atualizar Documentação
                Map<?, ?> dados = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String cpf = dados != null && dados.get( "cpf" ) != null ? dados.get( "cpf" ).toString() : "";
                String endereco = dados != null && dados.get( "endereco" ) != null ? dados.get( "endereco" ).toString() : "";
                String doc = dados != null && dados.get( "documento" ) != null ? dados.get( "documento" ).toString() : "rg_documento.pdf";

                dao.atualizarDocumentacao( id, cpf, endereco, doc );
                usuarioExistente.setCpf( cpf );
                usuarioExistente.setEndereco( endereco );
                usuarioExistente.setDocumentoIdentidade( doc );

                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Documentação enviada para análise com sucesso!", usuarioExistente ) );

            } else if ( parts.length > 1 && "candidatura".equalsIgnoreCase( parts[1] ) ) {
                // UC11: Candidatura a Cientista
                Map<?, ?> dados = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String lattes = dados != null && dados.get( "linkCurriculo" ) != null ? dados.get( "linkCurriculo" ).toString() : "";
                String area = dados != null && dados.get( "areaEspecialidade" ) != null ? dados.get( "areaEspecialidade" ).toString() : "";

                if ( lattes.trim().isEmpty() || area.trim().isEmpty() ) {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Link do currículo e área de especialidade são obrigatórios.", "" ) );
                } else {
                    dao.candidaturaCientista( id, lattes, area );
                    usuarioExistente.setLinkCurriculo( lattes );
                    usuarioExistente.setAreaEspecialidade( area );
                    usuarioExistente.setPapel( "CIENTISTA" );
                    usuarioExistente.setCargo( "Cientista Credenciado" );

                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Candidatura aprovada! Perfil de Cientista ativado.", usuarioExistente ) );
                }

            } else {
                // UC09: Alterar Dados Gerais
                Usuario dadosNovos = jsonb.fromJson( Utils.obterDados( request ), Usuario.class );
                if ( dadosNovos != null ) {
                    if ( dadosNovos.getNome() != null && !dadosNovos.getNome().trim().isEmpty() ) {
                        usuarioExistente.setNome( dadosNovos.getNome() );
                    }
                    if ( dadosNovos.getEmail() != null && !dadosNovos.getEmail().trim().isEmpty() ) {
                        usuarioExistente.setEmail( dadosNovos.getEmail() );
                    }
                    if ( dadosNovos.getSenha() != null && !dadosNovos.getSenha().trim().isEmpty() ) {
                        usuarioExistente.setSenha( dadosNovos.getSenha() );
                    }
                    dao.atualizar( usuarioExistente );
                    usuarioExistente.setSenha( null );

                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Dados pessoais atualizados com sucesso!", usuarioExistente ) );
                } else {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Nenhum dado informado para alteração.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao atualizar dados do usuário.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
    }

    @Override
    protected void doDelete( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        // UC12: Excluir Conta
        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( pathInfo == null || pathInfo.length() <= 1 ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID de usuário obrigatório na URL.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try ( UsuarioDAO dao = new UsuarioDAO() ) {
            int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
            Usuario usuario = dao.obterPorId( id );
            if ( usuario != null ) {
                dao.excluir( usuario );
                request.getSession().invalidate();
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Conta de usuário excluída com sucesso.", "" ) );
            } else {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Usuário não encontrado.", "" ) );
            }
        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao excluir conta.", exc.getMessage() ) );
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
