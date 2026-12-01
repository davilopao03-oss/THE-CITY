package modelo;

import java.util.ArrayList;
import java.util.List;

public class PaginasCombate {

    private int idPagina;
    private String nome; 
    private int custoLuz;
    private String descricao;
    private List<DadoPagina> dados;
    private List<Efeito> efeitosDaPagina;
    private String caminhoImagem;

    public PaginasCombate() {
        this.dados = new ArrayList<>();
        this.efeitosDaPagina = new ArrayList<>();
    }

    public PaginasCombate(int idPagina, String nome, int custoLuz, String descricao,
            List<DadoPagina> dados, List<Efeito> efeitosDaPagina) {
        this.idPagina = idPagina;
        this.nome = nome;
        this.custoLuz = custoLuz;
        this.descricao = descricao;
        this.dados = dados != null ? dados : new ArrayList<>();
        this.efeitosDaPagina = efeitosDaPagina != null ? efeitosDaPagina : new ArrayList<>();
    }

    public int getIdPagina() {
        return idPagina;
    }

    public void setIdPagina(int idPagina) {
        this.idPagina = idPagina;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCustoLuz() {
        return custoLuz;
    }

    public void setCustoLuz(int custoLuz) {
        this.custoLuz = custoLuz;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<DadoPagina> getDados() {
        return dados;
    }

    public void setDados(List<DadoPagina> dados) {
        this.dados = dados;
    }

    public List<Efeito> getEfeitosDaPagina() {
        return efeitosDaPagina;
    }

    public void setEfeitosDaPagina(List<Efeito> efeitosDaPagina) {
        this.efeitosDaPagina = efeitosDaPagina;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    public void setCaminhoImagem(String caminhoImagem) {
        this.caminhoImagem = caminhoImagem;
    }
}