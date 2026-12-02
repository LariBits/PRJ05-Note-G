package noteg.controladores.filtros;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro para habilitar Cross-Origin Resource Sharing (CORS) nos serviços RESTful.
 * Permite que a Single Page Application (SPA) em localhost:5500 ou live-server
 * se comunique com o servidor Tomcat em localhost:8080.
 *
 * @author Prof. Dr. David Buzatto
 */
@WebFilter( filterName = "CORSFilter", urlPatterns = { "/api/*" } )
public class CORSFilter implements Filter {

    private static final boolean BLOQUEAR_POR_DOMINIO = false;

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain )
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Configuração dos cabeçalhos CORS
        if ( !BLOQUEAR_POR_DOMINIO ) {
            httpResponse.setHeader( "Access-Control-Allow-Origin", "*" );
        } else {
            String origin = httpRequest.getHeader( "Origin" );
            if ( origin != null && ( origin.contains( "localhost" ) || origin.contains( "127.0.0.1" ) ) ) {
                httpResponse.setHeader( "Access-Control-Allow-Origin", origin );
            }
        }

        httpResponse.setHeader(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS"
        );
        httpResponse.setHeader(
                "Access-Control-Allow-Headers",
                "Content-Type, Authorization, X-Requested-With, Accept"
        );
        httpResponse.setHeader( "Access-Control-Max-Age", "3600" );

        // Trata requisições OPTIONS (preflight)
        if ( httpRequest.getMethod().equalsIgnoreCase( "OPTIONS" ) ) {
            httpResponse.setStatus( HttpServletResponse.SC_OK );
            return;
        }

        chain.doFilter( request, response );

    }

}
