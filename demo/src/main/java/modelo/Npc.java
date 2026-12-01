package modelo;

public class Npc {

    private int idNpc;
    private String nome;
    private Area area;

    public Npc() {
    }

    // sem esse toString um sout pode ser mostrado como modelo.Npc@1a2b3c, tabem
    // ajuda para ver o conteudo (idNpc e nome)
    @Override
    public String toString() {
        return "Npc{id=" + idNpc + ", nome='" + nome + "'}";
    }

    public Npc(int idNpc, String nome, Area area) {
        this.idNpc = idNpc;
        this.nome = nome;
        this.area = area;
    }

    public int getIdNpc() {
        return idNpc;
    }

    public void setIdNpc(int idNpc) {
        this.idNpc = idNpc;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }
}