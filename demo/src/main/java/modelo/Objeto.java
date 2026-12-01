package modelo;

public class Objeto {

    private int idObjeto;
    private String nome;
    private boolean interativo; 
    private Area area;       

    public Objeto() {
    }

    public Objeto(int idObjeto, String nome, boolean interativo, Area area) {
        this.idObjeto = idObjeto;
        this.nome = nome;
        this.interativo = interativo;
        this.area = area;
    }

    public int getIdObjeto() {
        return idObjeto;
    }

    public void setIdObjeto(int idObjeto) {
        this.idObjeto = idObjeto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean getInterativo() {
        return interativo;
    }

    public void setInterativo(boolean interativo) {
        this.interativo = interativo;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }
}