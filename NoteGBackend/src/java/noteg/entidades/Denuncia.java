package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entidade que representa uma Denúncia de artigo.
 * Cobre UC16, UC25, UC26, UC27.
 */
public class Denuncia implements Serializable {

    private int id;
    private int artigoId;
    private Integer usuarioDenuncianteId;
    private String titulo; // Título do artigo denunciado
    private String autor; // Autor do artigo denunciado
    private String motivo; // Ex: Plágio Integral, Fake News Científica, Linguagem Ofensiva
    private String categoria;
    private String detalhes;
    private String status; // PENDENTE, REJEITADA, ATENDIDA
    private String data; // Data formatada YYYY-MM-DD
    private Timestamp dataDenuncia;

    public Denuncia() {
        this.status = "PENDENTE";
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

    public Integer getUsuarioDenuncianteId() {
        return usuarioDenuncianteId;
    }

    public void setUsuarioDenuncianteId( Integer usuarioDenuncianteId ) {
        this.usuarioDenuncianteId = usuarioDenuncianteId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo( String titulo ) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor( String autor ) {
        this.autor = autor;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo( String motivo ) {
        this.motivo = motivo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria( String categoria ) {
        this.categoria = categoria;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public void setDetalhes( String detalhes ) {
        this.detalhes = detalhes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus( String status ) {
        this.status = status;
    }

    public String getData() {
        return data;
    }

    public void setData( String data ) {
        this.data = data;
    }

    public Timestamp getDataDenuncia() {
        return dataDenuncia;
    }

    public void setDataDenuncia( Timestamp dataDenuncia ) {
        this.dataDenuncia = dataDenuncia;
    }

}
