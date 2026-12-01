package modelo;

public class Passiva {

    private int idPassiva;
    private String nomeInterno;
    private String descricao;

    public Passiva() {
    }

    public Passiva(int idPassiva, String nomeInterno, String descricao) {
        this.idPassiva = idPassiva;
        this.nomeInterno = nomeInterno;
        this.descricao = descricao;
    }

    public int getIdPassiva() {
        return idPassiva;
    }

    public void setIdPassiva(int idPassiva) {
        this.idPassiva = idPassiva;
    }

    public String getNomeInterno() {
        return nomeInterno;
    }

    public void setNomeInterno(String nomeInterno) {
        this.nomeInterno = nomeInterno;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}