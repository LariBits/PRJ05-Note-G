package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade que representa um Fórum de discussões.
 * Cobre UC21, UC23, UC24.
 */
public class Forum implements Serializable {

    private int id;
    private String nome;
    private String categoria;
    private String descricao;
    private String status; // Ativo, Inativo
    private int topicosCount;
    private Timestamp dataCriacao;
    private List<Topico> topicos = new ArrayList<>();

    public Forum() {
        this.status = "Ativo";
    }

    public int getId() {
        return id;
    }

    public void setId( int id ) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome( String nome ) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria( String categoria ) {
        this.categoria = categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao( String descricao ) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus( String status ) {
        this.status = status;
    }

    public int getTopicosCount() {
        return topicosCount;
    }

    public void setTopicosCount( int topicosCount ) {
        this.topicosCount = topicosCount;
    }

    public Timestamp getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao( Timestamp dataCriacao ) {
        this.dataCriacao = dataCriacao;
    }

    public List<Topico> getTopicos() {
        return topicos;
    }

    public void setTopicos( List<Topico> topicos ) {
        this.topicos = topicos;
    }

}
