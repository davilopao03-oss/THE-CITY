package modelo;

public class Dialogo {

    private int idDialogo;
    private String texto;
    private Npc npc;

    public Dialogo() {
    }

    // sem esse toString um sout pode ser mostrado como modelo.Dialogo@1a2b3c, tavem
    // ajuda para ver o conteudo (id,texto,npc)
    @Override
    public String toString() {
        return "Dialogo{id=" + idDialogo + ", texto='" + texto + "', npc=" + npc + "}";
    }

    public Dialogo(int idDialogo, String texto, Npc npc) {
        this.idDialogo = idDialogo;
        this.texto = texto;
        this.npc = npc;
    }

    public int getIdDialogo() {
        return idDialogo;
    }

    public void setIdDialogo(int idDialogo) {
        this.idDialogo = idDialogo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Npc getNpc() {
        return npc;
    }

    public void setNpc(Npc npc) {
        this.npc = npc;
    }
}