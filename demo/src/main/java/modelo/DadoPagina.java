package modelo;

import java.util.Random;

public class DadoPagina {

    private static final Random RNG = new Random();

    private int idDado;
    private int ordem;
    private int valorMin;
    private int valorMax;
    private TipoDano tipoDano;
    private PaginasCombate pagina;

    public DadoPagina() {
    }

    public DadoPagina(int idDado, int ordem, int valorMin, int valorMax, TipoDano tipoDano, PaginasCombate pagina) {
        this.idDado = idDado;
        this.ordem = ordem;
        this.valorMin = valorMin;
        this.valorMax = valorMax;
        this.tipoDano = tipoDano;
        this.pagina = pagina;
    }

    public int rolar() {
        return RNG.nextInt((valorMax - valorMin) + 1) + valorMin;
    }

    public int getIdDado() {
        return idDado;
    }

    public void setIdDado(int idDado) {
        this.idDado = idDado;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public int getValorMin() {
        return valorMin;
    }

    public void setValorMin(int valorMin) {
        this.valorMin = valorMin;
    }

    public int getValorMax() {
        return valorMax;
    }

    public void setValorMax(int valorMax) {
        this.valorMax = valorMax;
    }

    public TipoDano getTipoDano() {
        return tipoDano;
    }

    public void setTipoDano(TipoDano tipoDano) {
        this.tipoDano = tipoDano;
    }

    public PaginasCombate getPagina() {
        return pagina;
    }

    public void setPagina(PaginasCombate pagina) {
        this.pagina = pagina;
    }
}