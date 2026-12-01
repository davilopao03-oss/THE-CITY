package modelo;

public class Area {

    private int IdArea;
    private String AreaNome;

    public Area() {

    }

    public Area(int idArea, String areaNome) {
        this.IdArea = idArea;
        this.AreaNome = areaNome;
    }

    public int getIdArea() {
        return IdArea;
    }

    public void setIdArea(int idArea) {
        this.IdArea = idArea;
    }

    public String getAreaNome() {
        return AreaNome;
    }

    public void setAreaNome(String areaNome) {
        this.AreaNome = areaNome;
    }

}