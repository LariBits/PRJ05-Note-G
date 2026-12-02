package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entidade que representa um comentário em um artigo.
 * Cobre UC14 e UC15.
 */
public class Comentario implements Serializable {

    private int id;
    private int artigoId;
    private int usuarioId;
    private String autor;
    private String avatar;
    private String texto;
    private String tempo; // Ex: "Há 2 horas", "Agora mesmo"
    private Timestamp dataComentario;

    public Comentario() {
    }

    public int getId() {
        return id;
    }

    public void setId( int id ) {
        this.id = id;
    }

    public int getArtigoId() {
        return artigoId;
    }

    public void setArtigoId( int artigoId ) {
        this.artigoId = artigoId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId( int usuarioId ) {
        this.usuarioId = usuarioId;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor( String autor ) {
        this.autor = autor;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar( String avatar ) {
        this.avatar = avatar;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto( String texto ) {
        this.texto = texto;
    }

    public String getTempo() {
        return tempo;
    }

    public void setTempo( String tempo ) {
        this.tempo = tempo;
    }

    public Timestamp getDataComentario() {
        return dataComentario;
    }

    public void setDataComentario( Timestamp dataComentario ) {
        this.dataComentario = dataComentario;
    }

}
