package modelo;

import java.sql.Timestamp;

public class SaveGame {

    private int idSave;
    private Timestamp dataSave;
    private int idAreaAtual;
    private int posicaoX;
    private int posicaoY;
    private int hpMaxAtual;
    private int luzMaxAtual;
    private int posturaMaxAtual;
    private String fixerGradeAtual;
    private Area area;
    private Livros livro;

    public SaveGame() {
    }

    public SaveGame(int idSave, Timestamp dataSave, int idAreaAtual, int posicaoX, int posicaoY, 
                    int hpMaxAtual, int luzMaxAtual, int posturaMaxAtual, String fixerGradeAtual, Area area, Livros livro) {
        this.idSave = idSave;
        this.dataSave = dataSave;
        this.idAreaAtual = idAreaAtual;
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.hpMaxAtual = hpMaxAtual;
        this.luzMaxAtual = luzMaxAtual;
        this.posturaMaxAtual = posturaMaxAtual;
        this.fixerGradeAtual = fixerGradeAtual;
        this.area = area;
        this.livro = livro;
    }

    public int getIdSave() {
        return idSave;
    }

    public void setIdSave(int idSave) {
        this.idSave = idSave;
    }

    public Timestamp getDataSave() {
        return dataSave;
    }

    public void setDataSave(Timestamp dataSave) {
        this.dataSave = dataSave;
    }

    public int getIdAreaAtual() {
        return idAreaAtual;
    }

    public void setIdAreaAtual(int idAreaAtual) {
        this.idAreaAtual = idAreaAtual;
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

    public int getHpMaxAtual() {
        return hpMaxAtual;
    }

    public void setHpMaxAtual(int hpMaxAtual) {
        this.hpMaxAtual = hpMaxAtual;
    }

    public int getLuzMaxAtual() {
        return luzMaxAtual;
    }

    public void setLuzMaxAtual(int luzMaxAtual) {
        this.luzMaxAtual = luzMaxAtual;
    }

    public int getPosturaMaxAtual() {
        return posturaMaxAtual;
    }

    public void setPosturaMaxAtual(int posturaMaxAtual) {
        this.posturaMaxAtual = posturaMaxAtual;
    }

    public String getFixerGradeAtual() {
        return fixerGradeAtual;
    }

    public void setFixerGradeAtual(String fixerGradeAtual) {
        this.fixerGradeAtual = fixerGradeAtual;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public Livros getLivro() {
        return livro;
    }

    public void setLivro(Livros livro) {
        this.livro = livro;
    }
}