//por enquanto inutil, já que eu coloquei o combate com cartas pre-feitas para agilisar, mas pode comentar

package controle;

import java.util.ArrayList;
import java.util.List;

import modelo.PaginaDoJogador;
import modelo.PaginasCombate;


public class ControleBaralho {

    public static final int TAMANHO_DECK = 9;
    public static final int MAX_COPIAS = 3;
    public static final int COPIAS_INICIAIS = 3;

    private final List<PaginaDoJogador> colecao;

    public ControleBaralho(List<PaginaDoJogador> colecao) {
        this.colecao = colecao;
    }

    // Coleção do New Game: cada página inicial, com COPIAS_INICIAIS cópias e nenhuma no baralho
    public static List<PaginaDoJogador> colecaoInicial(List<PaginasCombate> paginasIniciais) {
        List<PaginaDoJogador> lista = new ArrayList<>();
        for (PaginasCombate p : paginasIniciais) {
            lista.add(new PaginaDoJogador(p, COPIAS_INICIAIS, 0));
        }
        return lista;
    }

    public List<PaginaDoJogador> getColecao() {
        return colecao;
    }

    public int totalNoDeck() {
        int total = 0;
        for (PaginaDoJogador item : colecao) {
            total += item.getQuantidadeNoDeck();
        }
        return total;
    }

    // até quantas cópias dessa página podem entrar no baralho
    public int limiteDaPagina(PaginaDoJogador item) {
        return Math.min(MAX_COPIAS, item.getQuantidade());
    }

    public boolean podeAdicionar(PaginaDoJogador item) {
        return totalNoDeck() < TAMANHO_DECK
                && item.getQuantidadeNoDeck() < limiteDaPagina(item);
    }

    public boolean adicionar(PaginaDoJogador item) {
        if (!podeAdicionar(item)) {
            return false;
        }
        item.setQuantidadeNoDeck(item.getQuantidadeNoDeck() + 1);
        return true;
    }

    public boolean remover(PaginaDoJogador item) {
        if (item.getQuantidadeNoDeck() <= 0) {
            return false;
        }
        item.setQuantidadeNoDeck(item.getQuantidadeNoDeck() - 1);
        return true;
    }

    public boolean deckCompleto() {
        return totalNoDeck() == TAMANHO_DECK;
    }

    // As 9 páginas (repetidas conforme as cópias), prontas para virar um Baralho
    public List<PaginasCombate> montarListaDeck() {
        if (!deckCompleto()) {
            throw new IllegalStateException("O baralho precisa ter exatamente " + TAMANHO_DECK + " cartas.");
        }
        List<PaginasCombate> lista = new ArrayList<>();
        for (PaginaDoJogador item : colecao) {
            for (int i = 0; i < item.getQuantidadeNoDeck(); i++) {
                lista.add(item.getPagina());
            }
        }
        return lista;
    }
}
