package modelo;

public class DadosVelocidade {

    private int idSlot;
    private Combate combate;
    private ParticipanteCombate participante; // Dono deste dado de velocidade
    private int slotIndice;                   // 1º dado, 2º dado, e assim vai.
    private int valorRolado;                  // Número sorteado no início da cena (ex: 1 a 6)
    private PaginasCombate paginaEquipada;    // Carta/Página colocada neste dado neste turno (null se vazio)
    private DadosVelocidade slotAlvo;         // Dado inimigo em que este dado está mirando (null se sem alvo)

    public DadosVelocidade() {
    }

    public DadosVelocidade(int idSlot, Combate combate, ParticipanteCombate participante,
                           int slotIndice, int valorRolado, PaginasCombate paginaEquipada,
                           DadosVelocidade slotAlvo) {
        this.idSlot = idSlot;
        this.combate = combate;
        this.participante = participante;
        this.slotIndice = slotIndice;
        this.valorRolado = valorRolado;
        this.paginaEquipada = paginaEquipada;
        this.slotAlvo = slotAlvo;
    }

    public int getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(int idSlot) {
        this.idSlot = idSlot;
    }

    public Combate getCombate() {
        return combate;
    }

    public void setCombate(Combate combate) {
        this.combate = combate;
    }

    public ParticipanteCombate getParticipante() {
        return participante;
    }

    public void setParticipante(ParticipanteCombate participante) {
        this.participante = participante;
    }

    public int getSlotIndice() {
        return slotIndice;
    }

    public void setSlotIndice(int slotIndice) {
        this.slotIndice = slotIndice;
    }

    public int getValorRolado() {
        return valorRolado;
    }

    public void setValorRolado(int valorRolado) {
        this.valorRolado = valorRolado;
    }

    public PaginasCombate getPaginaEquipada() {
        return paginaEquipada;
    }

    public void setPaginaEquipada(PaginasCombate paginaEquipada) {
        this.paginaEquipada = paginaEquipada;
    }

    public DadosVelocidade getSlotAlvo() {
        return slotAlvo;
    }

    public void setSlotAlvo(DadosVelocidade slotAlvo) {
        this.slotAlvo = slotAlvo;
    }
}