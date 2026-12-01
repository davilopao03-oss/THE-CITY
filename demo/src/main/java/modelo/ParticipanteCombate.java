package modelo;

public class ParticipanteCombate {

    private int idParticipante;
    private Combate combate;
    private int idEntidade;
    private TipoEntidade tipoEntidade;
    private String nome;
    private int hpAtual;
    private int hpMax;
    private int posturaAtual;
    private int posturaMax;
    private int luzAtual;
    private int luzMax;
    private int moedasEmocao;
    private int nivelEmocaoAtual;
    private boolean staggered;
    private Resistencias resistencias = new Resistencias();
    private static final int[] MOEDAS_POR_NIVEL = { 3, 3, 5, 7, 9 };
    private java.util.List<Passiva> passivas = new java.util.ArrayList<>();
    private boolean RolandFase2 = false;
    private java.util.Set<String> passivaJaAtivada = new java.util.HashSet<>();

    public Resistencias getResistencias() {
        return resistencias;
    }

    public void setResistencias(Resistencias resistencias) {
        this.resistencias = resistencias;
    }

    public ParticipanteCombate() {
    }

    public ParticipanteCombate(int idParticipante, Combate combate, int idEntidade, TipoEntidade tipoEntidade,
            String nome, int hpMax, int posturaMax, int luzMax) {
        this.idParticipante = idParticipante;
        this.combate = combate;
        this.idEntidade = idEntidade;
        this.tipoEntidade = tipoEntidade;
        this.nome = nome;
        this.hpMax = hpMax;
        this.hpAtual = hpMax;
        this.posturaMax = posturaMax;
        this.posturaAtual = posturaMax;
        this.luzMax = luzMax;
        this.luzAtual = luzMax;
        this.moedasEmocao = 0;
        this.nivelEmocaoAtual = 0;
        this.staggered = false;
    }

    // Construtor do Danton
    public static ParticipanteCombate deDanton(int idParticipante, Combate combate, Danton d) {
        ParticipanteCombate p = new ParticipanteCombate(idParticipante, combate, d.getIdDanton(),
                TipoEntidade.DANTON, "Danton", d.getHpMax(), d.getPosturaMax(), d.getLuzMax());
        p.setResistencias(d.getResistencias().copiar());
        return p;
    }

    // Construtor do Inimigo
    public static ParticipanteCombate deInimigo(int idParticipante, Combate combate, Inimigo ini) {
        ParticipanteCombate p = new ParticipanteCombate(idParticipante, combate, ini.getIdInimigo(),
                TipoEntidade.INIMIGO, ini.getNome(), ini.getHpMax(), ini.getPostura(), ini.getLuzMax());
        p.setResistencias(ini.getResistencias().copiar());
        p.setPassivas(new java.util.ArrayList<>(ini.getPassivas()));
        return p;
    }

    // Aplica as resistências e dobra o dano se estiver no stado de Stagger
    public void receberDano(int danoHpBase, int danoPosturaBase, TipoDano tipo) {
        int multStagger = 1;
        if (staggered) {
            multStagger = 2;
        }

        int danoHpFinal = Math.round(danoHpBase * resistencias.getHp(tipo) * multStagger);
        this.hpAtual = Math.max(0, this.hpAtual - danoHpFinal);

        if (!staggered) {
            int danoPosturaFinal = Math.round(danoPosturaBase * resistencias.getStagger(tipo));
            this.posturaAtual = Math.max(0, this.posturaAtual - danoPosturaFinal);
            if (this.posturaAtual == 0) {
                this.staggered = true;
            }
        }
    }

    public void recuperarStagger() {
        if (this.staggered && isVivo()) {
            this.staggered = false;
            this.posturaAtual = this.posturaMax;
        }
    }

    public boolean ganharMoedaEmocao(int qtd) {
        if (nivelEmocaoAtual >= 5)
            return false;

        this.moedasEmocao += qtd;
        int necessarias = MOEDAS_POR_NIVEL[nivelEmocaoAtual];

        if (this.moedasEmocao >= necessarias) {
            this.moedasEmocao -= necessarias;
            this.nivelEmocaoAtual++;
            this.luzMax++;
            this.luzAtual = this.luzMax;
            return true;
        }
        return false;
    }

    public boolean temPassiva(String nomeInterno) {
        for (Passiva p : passivas) {
            if (p.getNomeInterno() != null && p.getNomeInterno().equalsIgnoreCase(nomeInterno)) {
                return true;
            }
        }
        return false;
    }

    public boolean ativarPassivaRoland(String nomeInterno) {
        if (temPassiva(nomeInterno) && !passivaJaAtivada.contains(nomeInterno)) {
            passivaJaAtivada.add(nomeInterno);
            return true;
        }
        return false;
    }

    public int AumentarSlotsEmocao() {
        if (staggered || !isVivo()) {
            return 0;
        }
        
        int totalSlots = 2;
        if (nivelEmocaoAtual >= 4) {
            totalSlots = 3;
        }
        return totalSlots;
    }

    public boolean isVivo() {
        return hpAtual > 0;
    }

    public boolean isStaggered() {
        return staggered;
    }

    public int getIdParticipante() {
        return idParticipante;
    }

    public void setIdParticipante(int idParticipante) {
        this.idParticipante = idParticipante;
    }

    public Combate getCombate() {
        return combate;
    }

    public void setCombate(Combate combate) {
        this.combate = combate;
    }

    public int getIdEntidade() {
        return idEntidade;
    }

    public void setIdEntidade(int idEntidade) {
        this.idEntidade = idEntidade;
    }

    public TipoEntidade getTipoEntidade() {
        return tipoEntidade;
    }

    public void setTipoEntidade(TipoEntidade tipoEntidade) {
        this.tipoEntidade = tipoEntidade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getHpAtual() {
        return hpAtual;
    }

    public void setHpAtual(int hpAtual) {
        this.hpAtual = hpAtual;
    }

    public int getHpMax() {
        return hpMax;
    }

    public void setHpMax(int hpMax) {
        this.hpMax = hpMax;
    }

    public int getPosturaAtual() {
        return posturaAtual;
    }

    public void setPosturaAtual(int posturaAtual) {
        this.posturaAtual = posturaAtual;
    }

    public int getPosturaMax() {
        return posturaMax;
    }

    public void setPosturaMax(int posturaMax) {
        this.posturaMax = posturaMax;
    }

    public int getLuzAtual() {
        return luzAtual;
    }

    public void setLuzAtual(int luzAtual) {
        this.luzAtual = luzAtual;
    }

    public int getLuzMax() {
        return luzMax;
    }

    public void setLuzMax(int luzMax) {
        this.luzMax = luzMax;
    }

    public int getMoedasEmocao() {
        return moedasEmocao;
    }

    public void setMoedasEmocao(int moedasEmocao) {
        this.moedasEmocao = moedasEmocao;
    }

    public int getNivelEmocaoAtual() {
        return nivelEmocaoAtual;
    }

    public void setNivelEmocaoAtual(int nivelEmocaoAtual) {
        this.nivelEmocaoAtual = nivelEmocaoAtual;
    }

    public void setStaggered(boolean staggered) {
        this.staggered = staggered;
    }

    public java.util.List<Passiva> getPassivas() {
        return passivas;
    }

    public void setPassivas(java.util.List<Passiva> passivas) {
        this.passivas = passivas;
    }

    public boolean isFase2Ativada() {
        return RolandFase2;
    }

    public void setFase2Ativada(boolean fase2Ativada) {
        this.RolandFase2 = fase2Ativada;
    }

    public boolean jaAtivouPassiva(String nomeInterno) {
        return passivaJaAtivada.contains(nomeInterno);
    }
}