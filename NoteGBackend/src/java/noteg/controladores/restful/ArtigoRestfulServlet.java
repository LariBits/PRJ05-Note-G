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
import noteg.dao.ComentarioDAO;
import noteg.dao.DenunciaDAO;
import noteg.entidades.Artigo;
import noteg.entidades.Comentario;
import noteg.entidades.Denuncia;
import noteg.utils.Utils;

/**
 * Servlet RESTful para Artigos e Interações Científicas.
 * Cobre UC13 (Pesquisar Artigos), UC14 (Ler Artigos), UC15 (Interagir com Artigo),
 * UC16 (Denunciar Artigos), UC18 (Criar Artigo), UC19 (Editar Artigo), UC20 (Gerenciar Artigos).
 *
 * @author Prof. Dr. David Buzatto
 */
@WebServlet( name = "ArtigoRestfulServlet", urlPatterns = { "/api/artigos/*" } )
public class ArtigoRestfulServlet extends HttpServlet {

    private Jsonb jsonb = JsonbBuilder.create();

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        try ( ArtigoDAO dao = new ArtigoDAO() ) {

            if ( pathInfo == null || pathInfo.equals( "/" ) ) {
                // UC13 e UC20: Listar todos ou filtrar
                String busca = request.getParameter( "busca" );
                String categoria = request.getParameter( "categoria" );
                String autorIdParam = request.getParameter( "autorId" );

                List<Artigo> lista;
                if ( autorIdParam != null && !autorIdParam.trim().isEmpty() ) {
                    int autorId = Integer.parseInt( autorIdParam.trim() );
                    lista = dao.obterPorAutor( autorId );
                } else if ( ( busca != null && !busca.trim().isEmpty() ) || ( categoria != null && !categoria.trim().isEmpty() ) ) {
                    lista = dao.pesquisar( busca, categoria );
                } else {
                    lista = dao.listarTodos();
                }

                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( lista );

            } else {
                // UC14: Ler Artigo por ID
                int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
                Artigo art = dao.obterPorId( id );
                if ( art != null ) {
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( art );
                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Artigo não encontrado.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao carregar artigo(s).", exc.getMessage() ) );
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
                // UC18: Criar Postagem / Artigo
                try ( ArtigoDAO dao = new ArtigoDAO() ) {
                    Artigo novoArtigo = jsonb.fromJson( Utils.obterDados( request ), Artigo.class );

                    if ( novoArtigo == null || novoArtigo.getTitulo() == null || novoArtigo.getTitulo().trim().isEmpty() ||
                         novoArtigo.getConteudo() == null || novoArtigo.getConteudo().trim().isEmpty() ) {
                        status = HttpServletResponse.SC_BAD_REQUEST;
                        jsonResposta = jsonb.toJson( new Resposta( "Título e conteúdo são obrigatórios.", "" ) );
                    } else {
                        if ( novoArtigo.getAutorId() <= 0 ) {
                            novoArtigo.setAutorId( 5 ); // Default: Elsa Larson
                        }
                        if ( novoArtigo.getResumo() == null || novoArtigo.getResumo().trim().isEmpty() ) {
                            int len = Math.min( novoArtigo.getConteudo().length(), 140 );
                            novoArtigo.setResumo( novoArtigo.getConteudo().substring( 0, len ) + "..." );
                        }
                        dao.salvar( novoArtigo );

                        status = HttpServletResponse.SC_CREATED;
                        response.setHeader( "Location", "/api/artigos/" + novoArtigo.getId() );
                        jsonResposta = jsonb.toJson( new Resposta( "Artigo cadastrado com sucesso!", novoArtigo ) );
                    }
                }

            } else {
                String[] parts = pathInfo.substring( 1 ).split( "/" );
                int id = Integer.parseInt( parts[0] );
                String subRecurso = parts.length > 1 ? parts[1].toLowerCase() : "";

                if ( "curtir".equals( subRecurso ) ) {
                    // UC15: Alternar curtida
                    try ( ArtigoDAO dao = new ArtigoDAO() ) {
                        Map<?, ?> dados = jsonb.fromJson( Utils.obterDados( request ), Map.class );
                        int usuarioId = dados != null && dados.get( "usuarioId" ) != null
                                ? Integer.parseInt( dados.get( "usuarioId" ).toString() )
                                : 5; // Default

                        boolean curtido = dao.toggleCurtida( id, usuarioId );
                        Artigo atualizado = dao.obterPorId( id );
                        if ( atualizado != null ) {
                            atualizado.setCurtido( curtido );
                        }
                        status = HttpServletResponse.SC_OK;
                        jsonResposta = jsonb.toJson( new Resposta( curtido ? "Artigo curtido!" : "Curtida removida.", atualizado ) );
                    }

                } else if ( "comentarios".equals( subRecurso ) ) {
                    // UC15: Adicionar comentário
                    try ( ComentarioDAO comDao = new ComentarioDAO() ) {
                        Comentario novoCom = jsonb.fromJson( Utils.obterDados( request ), Comentario.class );
                        if ( novoCom == null || novoCom.getTexto() == null || novoCom.getTexto().trim().isEmpty() ) {
                            status = HttpServletResponse.SC_BAD_REQUEST;
                            jsonResposta = jsonb.toJson( new Resposta( "O texto do comentário não pode estar vazio.", "" ) );
                        } else {
                            novoCom.setArtigoId( id );
                            if ( novoCom.getUsuarioId() <= 0 ) {
                                novoCom.setUsuarioId( 5 ); // Default Elsa
                            }
                            comDao.salvar( novoCom );

                            Comentario salvo = comDao.obterPorId( novoCom.getId() );
                            status = HttpServletResponse.SC_CREATED;
                            jsonResposta = jsonb.toJson( new Resposta( "Comentário adicionado com sucesso!", salvo ) );
                        }
                    }

                } else if ( "denunciar".equals( subRecurso ) ) {
                    // UC16: Denunciar Artigo
                    try ( DenunciaDAO denDao = new DenunciaDAO() ) {
                        Denuncia novaDen = jsonb.fromJson( Utils.obterDados( request ), Denuncia.class );
                        if ( novaDen == null || novaDen.getMotivo() == null || novaDen.getMotivo().trim().isEmpty() ) {
                            status = HttpServletResponse.SC_BAD_REQUEST;
                            jsonResposta = jsonb.toJson( new Resposta( "Selecione o motivo da denúncia.", "" ) );
                        } else {
                            novaDen.setArtigoId( id );
                            denDao.salvar( novaDen );
                            status = HttpServletResponse.SC_CREATED;
                            jsonResposta = jsonb.toJson( new Resposta( "Denúncia enviada à moderação com sucesso.", novaDen ) );
                        }
                    }

                } else {
                    status = HttpServletResponse.SC_NOT_FOUND;
                    jsonResposta = jsonb.toJson( new Resposta( "Ação desconhecida.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao processar requisição.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
    }

    @Override
    protected void doPut( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        // UC19: Editar Postagem / Artigo
        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( pathInfo == null || pathInfo.length() <= 1 ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID do artigo obrigatório na URL.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
            Artigo artigoExistente = dao.obterPorId( id );

            if ( artigoExistente == null ) {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Artigo não encontrado para atualização.", "" ) );
            } else {
                Artigo dadosAtualizados = jsonb.fromJson( Utils.obterDados( request ), Artigo.class );
                if ( dadosAtualizados != null ) {
                    if ( dadosAtualizados.getTitulo() != null ) artigoExistente.setTitulo( dadosAtualizados.getTitulo() );
                    if ( dadosAtualizados.getCategoria() != null ) artigoExistente.setCategoria( dadosAtualizados.getCategoria() );
                    if ( dadosAtualizados.getStatus() != null ) artigoExistente.setStatus( dadosAtualizados.getStatus() );
                    if ( dadosAtualizados.getConteudo() != null ) artigoExistente.setConteudo( dadosAtualizados.getConteudo() );
                    if ( dadosAtualizados.getResumo() != null ) artigoExistente.setResumo( dadosAtualizados.getResumo() );
                    if ( dadosAtualizados.getCitacao() != null ) artigoExistente.setCitacao( dadosAtualizados.getCitacao() );
                    if ( dadosAtualizados.getColaboradores() != null ) artigoExistente.setColaboradores( dadosAtualizados.getColaboradores() );

                    dao.atualizar( artigoExistente );
                    status = HttpServletResponse.SC_OK;
                    jsonResposta = jsonb.toJson( new Resposta( "Artigo atualizado com sucesso!", artigoExistente ) );
                } else {
                    status = HttpServletResponse.SC_BAD_REQUEST;
                    jsonResposta = jsonb.toJson( new Resposta( "Corpo da requisição vazio.", "" ) );
                }
            }

        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao atualizar artigo.", exc.getMessage() ) );
        }

        enviarResposta( response, status, jsonResposta );
    }

    @Override
    protected void doDelete( HttpServletRequest request, HttpServletResponse response )
            throws ServletException, IOException {

        // UC20: Excluir Artigo
        response.setContentType( "application/json;charset=UTF-8" );
        String pathInfo = request.getPathInfo();
        String jsonResposta;
        int status;

        if ( pathInfo == null || pathInfo.length() <= 1 ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID do artigo obrigatório na URL.", "" ) );
            enviarResposta( response, status, jsonResposta );
            return;
        }

        try ( ArtigoDAO dao = new ArtigoDAO() ) {
            int id = Integer.parseInt( pathInfo.substring( 1 ).split( "/" )[0] );
            Artigo art = dao.obterPorId( id );
            if ( art != null ) {
                dao.excluirPorId( id );
                status = HttpServletResponse.SC_OK;
                jsonResposta = jsonb.toJson( new Resposta( "Artigo excluído com sucesso.", "" ) );
            } else {
                status = HttpServletResponse.SC_NOT_FOUND;
                jsonResposta = jsonb.toJson( new Resposta( "Artigo não encontrado.", "" ) );
            }
        } catch ( NumberFormatException exc ) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            jsonResposta = jsonb.toJson( new Resposta( "ID inválido.", exc.getMessage() ) );
        } catch ( SQLException exc ) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            jsonResposta = jsonb.toJson( new Resposta( "Erro ao excluir artigo.", exc.getMessage() ) );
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
