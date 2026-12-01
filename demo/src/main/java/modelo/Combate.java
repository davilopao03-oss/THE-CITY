package modelo;

public class Combate {

    private int idCombate;
    private boolean resultado;
    private Dialogo dialogo;

    public Combate() {
    }
    public Combate(int idCombate, boolean resultado, Dialogo dialogo) {
        this.idCombate = idCombate;
        this.resultado = resultado;
        this.dialogo = dialogo;
    }

    public int getIdCombate() {
        return idCombate;
    }

    public void setIdCombate(int idCombate) {
        this.idCombate = idCombate;
    }

    public boolean getResultado() {
        return resultado;
    }

    public void setResultado(boolean resultado) {
        this.resultado = resultado;
    }

    public Dialogo getDialogo() {
        return dialogo;
    }

    public void setDialogo(Dialogo dialogo) {
        this.dialogo = dialogo;
    }
}