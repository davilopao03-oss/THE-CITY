package modelo;

public class Efeito {

    private int idEfeito;
    private String nomeInterno;
    private String descricao;
    private int valorBase;

    public Efeito() {

    }

    public Efeito(int idEfeito, String nomeInterno, String descricao, int valorBase) {
        this.idEfeito = idEfeito;
        this.nomeInterno = nomeInterno;
        this.descricao = descricao;
        this.valorBase = valorBase;
    }

    public int getIdEfeito() {
        return idEfeito;
    }

    public void setIdEfeito(int idEfeito) {
        this.idEfeito = idEfeito;
    }

    public String getNomeInterno() {
        return nomeInterno;
    }

    public void setNomeinterno(String nomeInterno) {
        this.nomeInterno = nomeInterno;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getValorbase() {
        return valorBase;
    }

    public void setValorbase(int valorBase){
        this.valorBase = valorBase;
    }
}