package modelo;

public class Fita {

    private int idFita;
    private String nomeFita;
    private String descricao;
    private String efeitoFita;

    public Fita() {

    }

    public Fita(int idFita, String nomeFita, String descricao, String efeitoFita) {
        this.idFita = idFita;
        this.nomeFita = nomeFita;
        this.descricao = descricao;
        this.efeitoFita = efeitoFita;
    }

    public int getIdFita() {
        return idFita;
    }

    public void setIdFita(int idFita) {
        this.idFita = idFita;
    }

    public String getNomeFita() {
        return nomeFita;
    }

    public void setNomeFita(String nomeFita) {
        this.nomeFita = nomeFita;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getEfeitoFita() {
        return efeitoFita;
    }

    public void setEfeitoFita(String efeitoFita){
        this.efeitoFita = efeitoFita;
    }
}