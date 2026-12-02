package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entidade que representa um Tópico dentro de um Fórum.
 * Cobre UC21 e UC22.
 */
public class Topico implements Serializable {

    private int id;
    private int forumId;
    private int usuarioId;
    private String titulo;
    private String mensagem;
    private String autor;
    private String data; // Formatado para exibição rápida
    private int respostas;
    private Timestamp dataCriacao;

    public Topico() {
    }

    public int getId() {
        return id;
    }

    public void setId( int id ) {
        this.id = id;
    }

    public int getForumId() {
        return forumId;
    }

    public void setForumId( int forumId ) {
        this.forumId = forumId;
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

    public String getAutor() {
        return autor;
    }

    public void setAutor( String autor ) {
        this.autor = autor;
    }

    public String getData() {
        return data;
    }

    public void setData( String data ) {
        this.data = data;
    }

    public int getRespostas() {
        return respostas;
    }

    public void setRespostas( int respostas ) {
        this.respostas = respostas;
    }

    public Timestamp getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao( Timestamp dataCriacao ) {
        this.dataCriacao = dataCriacao;
    }

}
