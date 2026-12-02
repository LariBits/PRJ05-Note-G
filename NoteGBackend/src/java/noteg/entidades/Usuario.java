package noteg.entidades;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entidade que representa um Usuário do sistema Note G# / Ada Web.
 * Cobre UC03, UC04, UC05, UC08, UC09, UC10, UC11, UC12, UC26, UC28, UC29.
 */
public class Usuario implements Serializable {

    private int id;
    private String nome;
    private String email;
    private String senha;
    private String papel; // VISITANTE, NAO_CIENTISTA, CIENTISTA, ADMIN
    private String status; // ATIVO, BANIDO
    private String cpf;
    private String endereco;
    private String documentoIdentidade;
    private String linkCurriculo;
    private String areaEspecialidade;
    private String cargo;
    private String avatar;
    private Timestamp dataCadastro;
    private Timestamp dataBanimento;
    private String tokenRecuperacao;

    public Usuario() {
        this.papel = "NAO_CIENTISTA";
        this.status = "ATIVO";
        this.avatar = "assets/images/faces/face1.jpg";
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

    public String getEmail() {
        return email;
    }

    public void setEmail( String email ) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha( String senha ) {
        this.senha = senha;
    }

    public String getPapel() {
        return papel;
    }

    public void setPapel( String papel ) {
        this.papel = papel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus( String status ) {
        this.status = status;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf( String cpf ) {
        this.cpf = cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco( String endereco ) {
        this.endereco = endereco;
    }

    public String getDocumentoIdentidade() {
        return documentoIdentidade;
    }

    public void setDocumentoIdentidade( String documentoIdentidade ) {
        this.documentoIdentidade = documentoIdentidade;
    }

    public String getLinkCurriculo() {
        return linkCurriculo;
    }

    public void setLinkCurriculo( String linkCurriculo ) {
        this.linkCurriculo = linkCurriculo;
    }

    public String getAreaEspecialidade() {
        return areaEspecialidade;
    }

    public void setAreaEspecialidade( String areaEspecialidade ) {
        this.areaEspecialidade = areaEspecialidade;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo( String cargo ) {
        this.cargo = cargo;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar( String avatar ) {
        this.avatar = avatar;
    }

    public Timestamp getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro( Timestamp dataCadastro ) {
        this.dataCadastro = dataCadastro;
    }

    public Timestamp getDataBanimento() {
        return dataBanimento;
    }

    public void setDataBanimento( Timestamp dataBanimento ) {
        this.dataBanimento = dataBanimento;
    }

    public String getTokenRecuperacao() {
        return tokenRecuperacao;
    }

    public void setTokenRecuperacao( String tokenRecuperacao ) {
        this.tokenRecuperacao = tokenRecuperacao;
    }

}
