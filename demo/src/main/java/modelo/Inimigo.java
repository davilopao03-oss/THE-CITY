package modelo;

public class Inimigo {

    private int idInimigo;
    private String nome;
    private int hpMax;
    private int luzMax;
    private int postura;
    private Resistencias resistencias = new Resistencias();
    private java.util.List<Passiva> passivas = new java.util.ArrayList<>();

    public Resistencias getResistencias() {
        return resistencias;
    }

    public void setResistencias(Resistencias resistencias) {
        this.resistencias = resistencias;
    }

     public Inimigo() {
        
    }
    //DEIXA O METODO VAZIO MESMO CASAGRANDE, o codigo em si é para preencher sozinho ao compor do caminho

    public Inimigo(int idInimigo, int hpMax, int luzMax, int postura) {
        this.idInimigo = idInimigo;
        this.hpMax = hpMax;
        this.luzMax = luzMax;
        this.postura = postura;
    }

    public int getIdInimigo() {
        return idInimigo;
    }

    public void setIdInimigo(int idInimigo) {
        this.idInimigo = idInimigo;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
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

    public int getPostura() {
        return postura;
    }

    public void setPostura(int postura) {
        this.postura = postura;
    }

    public java.util.List<Passiva> getPassivas() {
        return passivas;
    }
    
    public void setPassivas(java.util.List<Passiva> passivas) {
        this.passivas = passivas;
    }
}