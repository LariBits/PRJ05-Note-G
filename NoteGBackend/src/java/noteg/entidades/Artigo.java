package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade que representa um Artigo Científico / Postagem no Note G#.
 * Cobre UC13, UC14, UC15, UC16, UC18, UC19, UC20.
 */
public class Artigo implements Serializable {

    private int id;
    private String titulo;
    private String categoria;
    private String status; // Rascunho, Publicado, Em Revisão
    private String resumo;
    private String conteudo;
    private String citacao;
    private String tempoLeitura;
    private int curtidas;
    private Timestamp dataPublicacao;
    private int autorId;

    // Campos enriquecidos para o front-end
    private String autor;
    private String cargoAutor;
    private String avatarAutor;
    private boolean curtido;
    private List<String> colaboradores = new ArrayList<>();
    private List<Comentario> comentarios = new ArrayList<>();

    public Artigo() {
        this.status = "Rascunho";
        this.tempoLeitura = "5 minutos de leitura";
        this.curtidas = 0;
    }

    public int getId() {
        return id;
    }

    public void setId( int id ) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo( String titulo ) {
        this.titulo = titulo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria( String categoria ) {
        this.categoria = categoria;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus( String status ) {
        this.status = status;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo( String resumo ) {
        this.resumo = resumo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo( String conteudo ) {
        this.conteudo = conteudo;
    }

    public String getCitacao() {
        return citacao;
    }

    public void setCitacao( String citacao ) {
        this.citacao = citacao;
    }

    public String getTempoLeitura() {
        return tempoLeitura;
    }

    public void setTempoLeitura( String tempoLeitura ) {
        this.tempoLeitura = tempoLeitura;
    }

    public int getCurtidas() {
        return curtidas;
    }

    public void setCurtidas( int curtidas ) {
        this.curtidas = curtidas;
    }

    public Timestamp getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao( Timestamp dataPublicacao ) {
        this.dataPublicacao = dataPublicacao;
    }

    public int getAutorId() {
        return autorId;
    }

    public void setAutorId( int autorId ) {
        this.autorId = autorId;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor( String autor ) {
        this.autor = autor;
    }

    public String getCargoAutor() {
        return cargoAutor;
    }

    public void setCargoAutor( String cargoAutor ) {
        this.cargoAutor = cargoAutor;
    }

    public String getAvatarAutor() {
        return avatarAutor;
    }

    public void setAvatarAutor( String avatarAutor ) {
        this.avatarAutor = avatarAutor;
    }

    public boolean isCurtido() {
        return curtido;
    }

    public void setCurtido( boolean curtido ) {
        this.curtido = curtido;
    }

    public List<String> getColaboradores() {
        return colaboradores;
    }

    public void setColaboradores( List<String> colaboradores ) {
        this.colaboradores = colaboradores;
    }

    public List<Comentario> getComentarios() {
        return comentarios;
    }

    public void setComentarios( List<Comentario> comentarios ) {
        this.comentarios = comentarios;
    }

}
