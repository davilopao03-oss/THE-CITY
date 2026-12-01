package modelo;

import java.util.List;
import java.util.ArrayList;

public class Livros {

    private int idLivro;
    private String nome;
    private String descricao;
    
    private List<PaginasCombate> paginasDoLivro;
    private List<Passiva> passivasDoLivro;

    public Livros() {
        this.paginasDoLivro = new ArrayList<>();
        this.passivasDoLivro = new ArrayList<>();
    }

    public Livros(int idLivro, String nome, String descricao, 
                  List<PaginasCombate> paginasDoLivro, List<Passiva> passivasDoLivro) {
        this.idLivro = idLivro;
        this.nome = nome;
        this.descricao = descricao;
        this.paginasDoLivro = paginasDoLivro != null ? paginasDoLivro : new ArrayList<>();
        this.passivasDoLivro = passivasDoLivro != null ? passivasDoLivro : new ArrayList<>();
    }

    public int getIdLivro() {
        return idLivro;
    }

    public void setIdLivro(int idLivro) {
        this.idLivro = idLivro;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<PaginasCombate> getPaginasDoLivro() {
        return paginasDoLivro;
    }

    public void setPaginasDoLivro(List<PaginasCombate> paginasDoLivro) {
        this.paginasDoLivro = paginasDoLivro;
    }

    public List<Passiva> getPassivasDoLivro() {
        return passivasDoLivro;
    }

    public void setPassivasDoLivro(List<Passiva> passivasDoLivro) {
        this.passivasDoLivro = passivasDoLivro;
    }
}