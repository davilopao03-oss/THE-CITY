package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Baralho {

    public static final int TAMANHO_DECK = 9;
    public static final int MAO_INICIAL = 4;
    public static final int COMPRA_POR_TURNO = 1;
    public static final int COMPRA_NIVEL_EMOCAO_SUBIU = 2;
    public static final int MAX_MAO = 5;

    private final List<PaginasCombate> compra = new ArrayList<>();
    private final List<PaginasCombate> mao = new ArrayList<>();
    private final List<PaginasCombate> descarte = new ArrayList<>();

    public Baralho(List<PaginasCombate> paginas) {
        if (paginas == null || paginas.size() != TAMANHO_DECK) {
            throw new IllegalArgumentException(
                    "O baralho precisa ter exatamente " + TAMANHO_DECK + " páginas.");
        }
        compra.addAll(paginas);
        Collections.shuffle(compra);
    }

    public void comprarMaoInicial() {
        comprar(MAO_INICIAL);
    }

    public void comprarDoTurno(boolean nivelEmocaoSubiu) {
        if (nivelEmocaoSubiu) {
            comprar(COMPRA_NIVEL_EMOCAO_SUBIU);
        } else {
            comprar(COMPRA_POR_TURNO);
        }
    }

    public void adicionarNaMao(PaginasCombate pagina) {
        if (pagina != null) {
            mao.add(pagina);
        }
    }

    public int comprar(int quantidade) {
        int compradas = 0;
        for (int i = 0; i < quantidade; i++) {
            if (mao.size() >= MAX_MAO) {
                break;
            }
            if (compra.isEmpty()) {
                compra.addAll(descarte);
                descarte.clear();
                Collections.shuffle(compra);
            }
            if (compra.isEmpty()) {
                break;
            }
            mao.add(compra.remove(compra.size() - 1));
            compradas++;
        }
        return compradas;
    }

    public boolean usar(PaginasCombate pagina) {
        if (mao.remove(pagina)) {
            descarte.add(pagina);
            return true;
        }
        return false;
    }

    public List<PaginasCombate> getMao() {
        return new ArrayList<>(mao);
    }

    public int getQuantidadeCompra() {
        return compra.size();
    }

    public int getQuantidadeDescarte() {
        return descarte.size();
    }
}