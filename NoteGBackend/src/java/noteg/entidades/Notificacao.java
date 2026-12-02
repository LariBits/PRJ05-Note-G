package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entidade que representa uma Notificação do usuário.
 * Cobre UC17.
 */
public class Notificacao implements Serializable {

    private int id;
    private int usuarioId;
    private String titulo;
    private String mensagem;
    private boolean lida;
    private Timestamp dataEnvio;

    public Notificacao() {
        this.lida = false;
    }

    public int getId() {
        return id;
    }

    public void setId( int id ) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId( int usuarioId ) {
        this.usuarioId = usuarioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo( String titulo ) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem( String mensagem ) {
        this.mensagem = mensagem;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida( boolean lida ) {
        this.lida = lida;
    }

    public Timestamp getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio( Timestamp dataEnvio ) {
        this.dataEnvio = dataEnvio;
    }

}
