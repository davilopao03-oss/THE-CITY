package modelo;

public class PaginaDoJogador {

    private PaginasCombate pagina;
    private int quantidade;
    private int quantidadeNoDeck;

    public PaginaDoJogador() {
    }

    public PaginaDoJogador(PaginasCombate pagina, int quantidade, int quantidadeNoDeck) {
        this.pagina = pagina;
        this.quantidade = quantidade;
        this.quantidadeNoDeck = quantidadeNoDeck;
    }

    public PaginasCombate getPagina() {
        return pagina;
    }

    public void setPagina(PaginasCombate pagina) {
        this.pagina = pagina;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getQuantidadeNoDeck() {
        return quantidadeNoDeck;
    }

    public void setQuantidadeNoDeck(int quantidadeNoDeck) {
        this.quantidadeNoDeck = quantidadeNoDeck;
    }
}
