package modelo;

public class HistoricoCombate {

    private int idHistorico;
    private int numeroTurno;
    private Combate combate;
    private ParticipanteCombate atacante;
    private ParticipanteCombate defensor;
    private ParticipanteCombate vencedor; // null se o clash empatar
    private PaginasCombate paginasCombate;
    private int dadoOrdem;
    private int valorRoladoAtacante;
    private int valorRoladoDefensor;
    private TipoDano tipoDano;
    private int danoCausado;
    private int danoPosturaCausado;
    private String efeitoAplicado;

    public HistoricoCombate() {
    }

    public HistoricoCombate(int idHistorico, int numeroTurno, Combate combate,
            ParticipanteCombate atacante, ParticipanteCombate defensor,
            ParticipanteCombate vencedor, PaginasCombate paginasCombate,
            int dadoOrdem, int valorRoladoAtacante, int valorRoladoDefensor,
            TipoDano tipoDano, int danoCausado, int danoPosturaCausado,
            String efeitoAplicado) {
        this.idHistorico = idHistorico;
        this.numeroTurno = numeroTurno;
        this.combate = combate;
        this.atacante = atacante;
        this.defensor = defensor;
        this.vencedor = vencedor;
        this.paginasCombate = paginasCombate;
        this.dadoOrdem = dadoOrdem;
        this.valorRoladoAtacante = valorRoladoAtacante;
        this.valorRoladoDefensor = valorRoladoDefensor;
        this.tipoDano = tipoDano;
        this.danoCausado = danoCausado;
        this.danoPosturaCausado = danoPosturaCausado;
        this.efeitoAplicado = efeitoAplicado;
    }

   public int getIdHistorico() {
        return idHistorico;
    }

    public void setIdHistorico(int idHistorico) {
        this.idHistorico = idHistorico;
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public void setNumeroTurno(int numeroTurno) {
        this.numeroTurno = numeroTurno;
    }

    public Combate getCombate() {
        return combate;
    }

    public void setCombate(Combate combate) {
        this.combate = combate;
    }

    public ParticipanteCombate getAtacante() {
        return atacante;
    }

    public void setAtacante(ParticipanteCombate atacante) {
        this.atacante = atacante;
    }

    public ParticipanteCombate getDefensor() {
        return defensor;
    }

    public void setDefensor(ParticipanteCombate defensor) {
        this.defensor = defensor;
    }

    public ParticipanteCombate getVencedor() {
        return vencedor;
    }

    public void setVencedor(ParticipanteCombate vencedor) {
        this.vencedor = vencedor;
    }

    public PaginasCombate getPaginasCombate() {
        return paginasCombate;
    }

    public void setPaginasCombate(PaginasCombate paginasCombate) {
        this.paginasCombate = paginasCombate;
    }

    public int getDadoOrdem() {
        return dadoOrdem;
    }

    public void setDadoOrdem(int dadoOrdem) {
        this.dadoOrdem = dadoOrdem;
    }

    public int getValorRoladoAtacante() {
        return valorRoladoAtacante;
    }

    public void setValorRoladoAtacante(int valorRoladoAtacante) {
        this.valorRoladoAtacante = valorRoladoAtacante;
    }

    public int getValorRoladoDefensor() {
        return valorRoladoDefensor;
    }

    public void setValorRoladoDefensor(int valorRoladoDefensor) {
        this.valorRoladoDefensor = valorRoladoDefensor;
    }

    public TipoDano getTipoDano() {
        return tipoDano;
    }

    public void setTipoDano(TipoDano tipoDano) {
        this.tipoDano = tipoDano;
    }

    public int getDanoCausado() {
        return danoCausado;
    }

    public void setDanoCausado(int danoCausado) {
        this.danoCausado = danoCausado;
    }

    public int getDanoPosturaCausado() {
        return danoPosturaCausado;
    }

    public void setDanoPosturaCausado(int danoPosturaCausado) {
        this.danoPosturaCausado = danoPosturaCausado;
    }

    public String getEfeitoAplicado() {
        return efeitoAplicado;
    }

    public void setEfeitoAplicado(String efeitoAplicado) {
        this.efeitoAplicado = efeitoAplicado;
    }
}