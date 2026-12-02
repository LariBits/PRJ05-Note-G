package noteg.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import jakarta.servlet.http.HttpServletRequest;
import noteg.excecoes.ValidacaoException;

/**
 * Utilitários para parsing de requisições, leitura de corpo JSON e validações.
 * Baseado no padrão do livro de David Buzatto.
 */
public abstract class Utils {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern( "yyyy-MM-dd" );

    /**
     * Lê o corpo completo de uma requisição HTTP como String (payload JSON).
     */
    public static String obterDados( HttpServletRequest request ) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try ( BufferedReader reader = request.getReader() ) {
            while ( ( line = reader.readLine() ) != null ) {
                sb.append( line );
            }
        }
        return sb.toString();
    }

    /**
     * Extrai um ID numérico a partir do PathInfo da requisição.
     * Ex: "/42" -> 42. Retorna null se não houver ID válido.
     */
    public static Integer extrairIdPath( HttpServletRequest request ) {
        String pathInfo = request.getPathInfo();
        if ( pathInfo != null && pathInfo.length() > 1 ) {
            try {
                String[] parts = pathInfo.split( "/" );
                for ( String part : parts ) {
                    if ( !part.isEmpty() ) {
                        return Integer.valueOf( part );
                    }
                }
            } catch ( NumberFormatException exc ) {
                return null;
            }
        }
        return null;
    }

    public static Long getLong( HttpServletRequest request, String nomeParametro ) {
        Long v = null;
        try {
            String param = request.getParameter( nomeParametro );
            if ( param != null ) {
                v = Long.valueOf( param );
            }
        } catch ( NumberFormatException exc ) {
        }
        return v;
    }

    public static Integer getInt( HttpServletRequest request, String nomeParametro ) {
        Integer v = null;
        try {
            String param = request.getParameter( nomeParametro );
            if ( param != null ) {
                v = Integer.valueOf( param );
            }
        } catch ( NumberFormatException exc ) {
        }
        return v;
    }

    public static Date getDate( String data ) {
        Date d = null;
        try {
            if ( data != null && !data.trim().isEmpty() ) {
                d = Date.valueOf( LocalDate.parse( data, DTF ) );
            }
        } catch ( DateTimeParseException exc ) {
        }
        return d;
    }

    public static BigDecimal getBigDecimal( String valor ) {
        BigDecimal v = null;
        try {
            if ( valor != null && !valor.trim().isEmpty() ) {
                v = new BigDecimal( valor );
            }
        } catch ( NumberFormatException exc ) {
        }
        return v;
    }

}
