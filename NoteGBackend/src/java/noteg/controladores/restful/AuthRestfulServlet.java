package noteg.controladores.restful;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Map;
import java.util.Random;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import noteg.dao.UsuarioDAO;
import noteg.entidades.Usuario;
import noteg.utils.Utils;

/**
 * Servlet RESTful para Autenticação e Gestão de Sessão.
 * Cobre UC04 (Cadastro de Visitante), UC05 (Login), UC06 (Logout), UC07 (Recuperar Senha).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "AuthRestfulServlet", urlPatterns = { "/api/auth/*" } )
public class AuthRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( "/session".equals( pathInfo ) || "/me".equals( pathInfo ) ) {
            HttpSession session = request.getSession( false );
            if ( session != null && session.getAttribute( "usuarioLogado" ) != null ) {
                Usuario u = (Usuario) session.getAttribute( "usuarioLogado" );
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Usuário autenticado.", u ) );
            } else {
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Nenhum usuário logado.", null ) );
            }
        } else {
            status = HttpServletResponse.SC_NOT_FOUND;
            jsonResposta = jsonb.toJson( new Resposta( "Endpoint não encontrado.", "" ) );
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

        try ( UsuarioDAO dao = new UsuarioDAO() ) {

            if ( "/login".equals( pathInfo ) ) {
                // UC05: Login
                Map<?, ?> credenciais = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String email = credenciais != null && credenciais.get( "email" ) != null ? credenciais.get( "email" ).toString().trim() : "";
                String senha = credenciais != null && credenciais.get( "senha" ) != null ? credenciais.get( "senha" ).toString() : "";

                if ( email.isEmpty() || senha.isEmpty() ) {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "E-mail e senha são obrigatórios.", "" ) );
                } else {
                    Usuario usuario = dao.autenticar( email, senha );
                    if ( usuario == null ) {
                        status = HttpServletResponse.SC_UNAUTHORIZED;
                        jsonResposta = jsonb.toJson( new Resposta( "E-mail ou senha inválidos.", "" ) );
                    } else if ( "BANIDO".equalsIgnoreCase( usuario.getStatus() ) ) {
                        // CA04: Usuário banido
                        status = HttpServletResponse.SC_FORBIDDEN;
                        jsonResposta = jsonb.toJson( new Resposta( "Conta suspensa/banida por moderação.", usuario ) );
                    } else {
                        // Sucesso
                        HttpSession session = request.getSession( true );
                        session.setAttribute( "usuarioLogado", usuario );
                        status = HttpServletResponse.SC_OK;
                        jsonResposta = jsonb.toJson( new Resposta( "Login realizado com sucesso!", usuario ) );
                    }
                }

            } else if ( "/register".equals( pathInfo ) || "/cadastrar".equals( pathInfo ) ) {
                // UC04: Cadastro de Visitante
                Usuario novoUsuario = jsonb.fromJson( Utils.obterDados( request ), Usuario.class );

                if ( novoUsuario == null || novoUsuario.getNome() == null || novoUsuario.getNome().trim().isEmpty() ||
                     novoUsuario.getEmail() == null || novoUsuario.getEmail().trim().isEmpty() ||
                     novoUsuario.getSenha() == null || novoUsuario.getSenha().length() < 6 ) {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Preencha todos os campos obrigatórios (senha mínima de 6 caracteres).", "" ) );
                } else {
                    Usuario existente = dao.obterPorEmail( novoUsuario.getEmail().trim() );
                    if ( existente != null ) {
                        // CA02: E-mail já cadastrado
                        status = HttpServletResponse.SC_CONFLICT;
                        jsonResposta = jsonb.toJson( new Resposta( "Este endereço de e-mail já está em uso.", "" ) );
                    } else {
                        novoUsuario.setPapel( "NAO_CIENTISTA" );
                        novoUsuario.setStatus( "ATIVO" );
                        dao.salvar( novoUsuario );

                        HttpSession session = request.getSession( true );
                        session.setAttribute( "usuarioLogado", novoUsuario );

                        status = HttpServletResponse.SC_CREATED;
                        jsonResposta = jsonb.toJson( new Resposta( "Conta criada com sucesso!", novoUsuario ) );
                    }
                }

            } else if ( "/logout".equals( pathInfo ) || "/sair".equals( pathInfo ) ) {
                // UC06: Sair da conta
                HttpSession session = request.getSession( false );
                if ( session != null ) {
                    session.invalidate();
                }
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Logout efetuado com sucesso.", "" ) );

            } else if ( "/recover".equals( pathInfo ) || "/recuperar".equals( pathInfo ) ) {
                // UC07: Recuperar Senha - Envia Código
                Map<?, ?> payload = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String email = payload != null && payload.get( "email" ) != null ? payload.get( "email" ).toString().trim() : "";

                Usuario u = dao.obterPorEmail( email );
                if ( u != null ) {
                    String codigo = String.format( "%06d", new Random().nextInt( 999999 ) );
                    dao.salvarTokenRecuperacao( email, codigo );
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Código de verificação enviado para " + email, Map.of( "email", email, "codigoMock", codigo ) ) );
                } else {
                    // Por segurança não revela existência de e-mail
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Se o e-mail estiver cadastrado, o código foi enviado.", "" ) );
                }

            } else if ( "/reset".equals( pathInfo ) || "/redefinir".equals( pathInfo ) ) {
                // UC07: Redefinir Senha
                Map<?, ?> payload = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                String email = payload != null && payload.get( "email" ) != null ? payload.get( "email" ).toString().trim() : "";
                String codigo = payload != null && payload.get( "codigo" ) != null ? payload.get( "codigo" ).toString().trim() : "";
                String novaSenha = payload != null && payload.get( "novaSenha" ) != null ? payload.get( "novaSenha" ).toString() : "";

                boolean redefinido = dao.redefinirSenhaComToken( email, codigo, novaSenha );
                if ( redefinido ) {
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Senha redefinida com sucesso!", "" ) );
                } else {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Código de verificação inválido ou expirado.", "" ) );
                }

            } else {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Ação desconhecida.", "" ) );
            }

        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro no banco de dados.", exc.getMessage() ) );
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
