package modelo;

public class Danton {

    private int idDanton;
    private int hpMax;
    private int luzMax;
    private String rankingFixer;
    private int posicaoX;
    private int posicaoY;
    private int posturaMax;
    private Fita fita;
    private Area area;
    private Resistencias resistencias = new Resistencias();

    public Resistencias getResistencias() {
        return resistencias;
    }

    public void setResistencias(Resistencias resistencias) {
        this.resistencias = resistencias;
    }

    public Danton() {
    }

    public Danton(int idDanton, int hpMax, int luzMax, String rankingFixer, int posicaoX, int posicaoY,
            int posturaMax, Fita fita, Area area) {
        this.idDanton = idDanton;
        this.hpMax = hpMax;
        this.luzMax = luzMax;
        this.rankingFixer = rankingFixer;
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.posturaMax = posturaMax;
        this.fita = fita;
        this.area = area;
    }

    public int getIdDanton() {
        return idDanton;
    }

    public void setIdDanton(int idDanton) {
        this.idDanton = idDanton;
    }

    public int getHpMax() {
        return hpMax;
    }

    public void setHpMax(int hpMax) {
        this.hpMax = hpMax;
    }

    public int getLuzMax() {
        return luzMax;
    }

    public void setLuzMax(int luzMax) {
        this.luzMax = luzMax;
    }

    public String getRankingFixer() {
        return rankingFixer;
    }

    public void setRankingFixer(String rankingFixer) {
        this.rankingFixer = rankingFixer;
    }

    public int getPosicaoX() {
        return posicaoX;
    }

    public void setPosicaoX(int posicaoX) {
        this.posicaoX = posicaoX;
    }

    public int getPosicaoY() {
        return posicaoY;
    }

    public void setPosicaoY(int posicaoY) {
        this.posicaoY = posicaoY;
    }

    public int getPosturaMax() {
        return posturaMax;
    }

    public void setPosturaMax(int posturaMax) {
        this.posturaMax = posturaMax;
    }

    public Fita getFita() {
        return fita;
    }

    public void setFita(Fita fita) {
        this.fita = fita;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }
}