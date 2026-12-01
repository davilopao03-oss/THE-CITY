package controle;

import modelo.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class MotorCombate {

    private static final Random RNG = new Random();

    private Combate combate;
    private ParticipanteCombate Danton;
    private Baralho baralhoJogador;
    private List<ParticipanteCombate> inimigos;
    private List<DadosVelocidade> slotsTurno = new ArrayList<>();
    private List<HistoricoCombate> historico = new ArrayList<>();
    private int numeroTurno = 0;
    private java.util.Map<ParticipanteCombate, Boolean> subiuEmocao = new java.util.HashMap<>();
    private java.util.Map<DadosVelocidade, DadosVelocidade> alvosOriginais = new java.util.HashMap<>();
    private boolean fase2Ativa = false;

    public MotorCombate(Combate combate, Baralho baralhoJogador,
            List<ParticipanteCombate> inimigos, ParticipanteCombate Danton) {
        this.combate = combate;
        this.Danton = Danton;
        this.baralhoJogador = baralhoJogador;
        this.inimigos = inimigos;
    }

    public void iniciaCena() {
        numeroTurno++;
        slotsTurno.clear();
        alvosOriginais.clear();

        if (numeroTurno == 1) {
            baralhoJogador.comprarMaoInicial();
        } else {
            for (ParticipanteCombate ini : inimigos) {
                if (ini.isVivo()) {
                    if (ini.getHpAtual() < 35 && ini.ativarPassivaRoland("The_Black_Silence")) {
                        ini.setStaggered(false);
                        ini.setPosturaAtual(ini.getPosturaMax());
                        ini.setLuzMax(ini.getLuzMax() + 2);
                        ini.setNivelEmocaoAtual(Math.max(4, ini.getNivelEmocaoAtual()));
                        Danton.setLuzMax(Danton.getLuzMax() + 2);
                    }
                    if (ini.jaAtivouPassiva("The_Black_Silence")) {
                        fase2Ativa = true;
                    }
                }
            }

            Danton.recuperarStagger();
            boolean dantonSubiu = subiuEmocao.getOrDefault(Danton, false);
            if (!Danton.isStaggered()) {
                if (fase2Ativa) {
                    Danton.setLuzAtual(Math.min(Danton.getLuzMax(), Danton.getLuzAtual() + 5));
                } else if (!dantonSubiu) {
                    Danton.setLuzAtual(Math.min(Danton.getLuzMax(), Danton.getLuzAtual() + 1));
                }
                baralhoJogador.comprarDoTurno(dantonSubiu);
                subiuEmocao.put(Danton, false);
            }

            for (ParticipanteCombate ini : inimigos) {
                if (ini.isVivo()) {
                    ini.recuperarStagger();
                    boolean iniSubiu = subiuEmocao.getOrDefault(ini, false);
                    if (!ini.isStaggered()) {
                        if (fase2Ativa) {
                            ini.setLuzAtual(Math.min(ini.getLuzMax(), ini.getLuzAtual() + 5));
                        } else if (!iniSubiu) {
                            ini.setLuzAtual(Math.min(ini.getLuzMax(), ini.getLuzAtual() + 1));
                        }
                    }
                }
            }
        }

        // Dados de velocidade do Danton
        int qtdDadosDanton = Danton.AumentarSlotsEmocao();
        for (int i = 1; i <= qtdDadosDanton; i++) {
            int rolado = RNG.nextInt(6) + 1;
            slotsTurno.add(new DadosVelocidade(slotsTurno.size() + 1, combate, Danton, i, rolado, null, null));
        }

        // Dados de velocidade dos inimigos vivos
        for (ParticipanteCombate ini : inimigos) {
            if (!ini.isVivo() || ini.isStaggered())
                continue;
            int qtdDadosIni = ini.AumentarSlotsEmocao();
            int bonusVelocidadeRoland = 0;
            if (ini.jaAtivouPassiva("The_Black_Silence")) {
                bonusVelocidadeRoland = 2;
            }
            for (int i = 1; i <= qtdDadosIni; i++) {
                int rolado = RNG.nextInt(5) + 1 + bonusVelocidadeRoland;
                slotsTurno.add(new DadosVelocidade(slotsTurno.size() + 1, combate, ini, i, rolado, null, null));
            }
        }

        slotsTurno.sort(Comparator.comparingInt(DadosVelocidade::getValorRolado).reversed());
    }

    // a ação do inimigo atacar o Danton
    public void prepararAcoesInimigos(java.util.Map<ParticipanteCombate, Baralho> baralhosInimigos) {
        List<DadosVelocidade> slotsDanton = getSlotsDoParticipante(Danton);
        if (slotsDanton.isEmpty())
            return;

        // cada inimigo vivo compra uma carta por cena

        for (ParticipanteCombate ini : inimigos) {
            if (!ini.isVivo() || ini.isStaggered())
                continue;
            Baralho deckInimigo = baralhosInimigos.get(ini);
            if (deckInimigo == null)
                continue;

            boolean iniSubiu = subiuEmocao.getOrDefault(ini, false);
            if (numeroTurno == 1) {
                deckInimigo.comprarMaoInicial();
            } else {
                deckInimigo.comprarDoTurno(iniSubiu);
            }
            subiuEmocao.put(ini, false);
        }

        for (DadosVelocidade slotIni : slotsTurno) {
            ParticipanteCombate ini = slotIni.getParticipante();
            if (ini.getTipoEntidade() != TipoEntidade.INIMIGO || !ini.isVivo() || ini.isStaggered())
                continue;

            Baralho deckInimigo = baralhosInimigos.get(ini);
            if (deckInimigo == null)
                continue;

            List<PaginasCombate> usaveis = new ArrayList<>();
            for (PaginasCombate pag : deckInimigo.getMao()) {
                if (pag.getCustoLuz() <= ini.getLuzAtual()) {
                    usaveis.add(pag);
                }
            }

            if (!usaveis.isEmpty()) {
                PaginasCombate escolhida = usaveis.get(RNG.nextInt(usaveis.size()));
                deckInimigo.usar(escolhida);
                ini.setLuzAtual(ini.getLuzAtual() - escolhida.getCustoLuz());
                slotIni.setPaginaEquipada(escolhida);
                slotIni.setSlotAlvo(slotsDanton.get(RNG.nextInt(slotsDanton.size())));
            }

            if (ini.jaAtivouPassiva("The_Black_Silence")) {
                while (deckInimigo.getMao().size() < 3) {
                    deckInimigo.comprar(1);
                }
            }
        }
    }

    public boolean equiparPaginaDanton(DadosVelocidade slotsDanton, PaginasCombate pagina, DadosVelocidade slotAlvo) {
        if (slotsDanton == null || pagina == null || slotAlvo == null)
            return false;

        if (slotsDanton.getParticipante() != Danton)
            return false;

        int luzDisponivel = Danton.getLuzAtual();

        if (slotsDanton.getPaginaEquipada() != null) {
            luzDisponivel += slotsDanton.getPaginaEquipada().getCustoLuz();
        }

        if (pagina.getCustoLuz() > luzDisponivel) {
            return false;
        }

        int naMao = 0;

        for (PaginasCombate p : baralhoJogador.getMao()) {
            if (p == pagina)
                naMao++;
        }

        int jaEquipadas = 0;

        for (DadosVelocidade s : getSlotsDoParticipante(Danton)) {
            if (s != slotsDanton && s.getPaginaEquipada() == pagina)
                jaEquipadas++;
        }

        if (jaEquipadas >= naMao) {
            return false;
        } // anotação caso esqueca: impede que a mesma pagina possa ser colocada em varios
          // slots
          // do que as copias na mão do baralho en si

        restaurarAlvos(slotsDanton);

        if (slotsDanton.getValorRolado() > slotAlvo.getValorRolado() && slotAlvo.getPaginaEquipada() != null) {
            if (!alvosOriginais.containsKey(slotAlvo)) {
                alvosOriginais.put(slotAlvo, slotAlvo.getSlotAlvo());
            }
            slotAlvo.setSlotAlvo(slotsDanton);
        }

        if (slotsDanton.getParticipante() != Danton)
            return false;

        if (slotAlvo.getParticipante() == Danton)
            return false;

        Danton.setLuzAtual(luzDisponivel - pagina.getCustoLuz());
        slotsDanton.setPaginaEquipada(pagina);
        slotsDanton.setSlotAlvo(slotAlvo);
        return true;
    }

    public void removerPaginaDanton(DadosVelocidade slotsDanton) {
        restaurarAlvos(slotsDanton);
        if (slotsDanton == null || slotsDanton.getParticipante() != Danton || slotsDanton.getPaginaEquipada() == null)  
            return;
            restaurarAlvos(slotsDanton);

        Danton.setLuzAtual(Danton.getLuzAtual() + slotsDanton.getPaginaEquipada().getCustoLuz());
        slotsDanton.setPaginaEquipada(null);
        slotsDanton.setSlotAlvo(null);

        for (DadosVelocidade slotInimigo : slotsTurno) {
            if (slotInimigo.getSlotAlvo() == slotsDanton && alvosOriginais.containsKey(slotInimigo)) {
                slotInimigo.setSlotAlvo(alvosOriginais.remove(slotInimigo));
            }
        }
    }

    public void comecarCena() {
        historico.clear();
        List<DadosVelocidade> jaEscolhido = new ArrayList<>();
        int usadasDanton = 0;

        for (DadosVelocidade s : getSlotsDoParticipante(Danton)) {
            if (s.getPaginaEquipada() != null) {
                baralhoJogador.usar(s.getPaginaEquipada());
                usadasDanton++;
            }
        }

        if (Danton.getNivelEmocaoAtual() >= 5 && usadasDanton >= 2) {
            baralhoJogador.comprar(1);
        }

        for (DadosVelocidade slot : slotsTurno) {
            if (jaEscolhido.contains(slot))
                continue;
            if (!slot.getParticipante().isVivo() || slot.getParticipante().isStaggered())
                continue;
            if (slot.getPaginaEquipada() == null || slot.getSlotAlvo() == null)
                continue;

            DadosVelocidade alvo = slot.getSlotAlvo();
            ParticipanteCombate p2 = alvo.getParticipante();
            if (!p2.isVivo())
                continue;

            boolean isClash = (alvo.getPaginaEquipada() != null
                    && (alvo.getSlotAlvo() == slot || slot.getValorRolado() > alvo.getValorRolado())
                    && !jaEscolhido.contains(alvo) && !p2.isStaggered());

            if (isClash) {
                jaEscolhido.add(slot);
                jaEscolhido.add(alvo);
                alvo.setSlotAlvo(slot);
                calcularClash(slot, alvo);
            } else {
                jaEscolhido.add(slot);
                calcularAtaqueUnilateral(slot, p2);
            }
            if (CombateEncerrado())
                break;

        }
        if (CombateEncerrado() && combate != null) {
            combate.setResultado(dantonVenceu());
        }
    }

    private void calcularClash(DadosVelocidade s1, DadosVelocidade s2) {
        ParticipanteCombate p1 = s1.getParticipante();
        ParticipanteCombate p2 = s2.getParticipante();
        PaginasCombate pag1 = s1.getPaginaEquipada();
        PaginasCombate pag2 = s2.getPaginaEquipada();

        List<DadoPagina> dados1 = pag1.getDados();
        List<DadoPagina> dados2 = pag2.getDados();
        int idx1 = 0, idx2 = 0;

        while (idx1 < dados1.size() || idx2 < dados2.size()) {
            if (!p1.isVivo() || !p2.isVivo())
                break;

            if (idx1 >= dados1.size()) {
                aplicarUnilateral(p2, p1, pag2, dados2.get(idx2++));
                continue;
            }
            if (idx2 >= dados2.size()) {
                aplicarUnilateral(p1, p2, pag1, dados1.get(idx1++));
                continue;
            }

            DadoPagina d1 = dados1.get(idx1);
            DadoPagina d2 = dados2.get(idx2);

            int r1 = d1.rolar();

            if (p1.jaAtivouPassiva("The_Black_Silence") && isOfensivo(d1.getTipoDano())) {
                r1 = r1 + 1;
            }

            int r2 = d2.rolar();

            if (p2.jaAtivouPassiva("The_Black_Silence") && isOfensivo(d2.getTipoDano())) {
                r2 = r2 + 1;
            }

            if (p1.ganharMoedaEmocao(1)) {
                subiuEmocao.put(p1, true);
            }
            if (p2.ganharMoedaEmocao(1)) {
                subiuEmocao.put(p2, true);
            }

            if (r1 > r2) {
                calcularVitoriaDado(p1, p2, pag1, d1, r1, d2, r2);
                idx2++;
                if (!(d1.getTipoDano() == TipoDano.ESQUIVA && isOfensivo(d2.getTipoDano()))) {
                    idx1++;
                }
            } else if (r2 > r1) {
                calcularVitoriaDado(p2, p1, pag2, d2, r2, d1, r1);
                idx1++;
                if (!(d2.getTipoDano() == TipoDano.ESQUIVA && isOfensivo(d1.getTipoDano()))) {
                    idx2++;
                }
            } else {
                registrarNoHistorico(p1, p2, null, pag1, d1.getOrdem(), r1, r2, d1.getTipoDano(), 0, 0, "Empate");
                idx1++;
                idx2++;
            }
        }
    }

    private void calcularVitoriaDado(ParticipanteCombate vencedor, ParticipanteCombate perdedor,
            PaginasCombate pagVencedora, DadoPagina dVenc, int rVenc, DadoPagina dPerd, int rPerd) {

        int danoHp = 0;
        int danoPostura = 0;

        if (isOfensivo(dVenc.getTipoDano())) {
            if (dPerd.getTipoDano() == TipoDano.BLOQUEIO) {
                danoHp = Math.max(0, rVenc - rPerd);
                danoPostura = danoHp;
            } else {
                danoHp = rVenc;
                danoPostura = rVenc;
            }
            perdedor.receberDano(danoHp, danoPostura, dVenc.getTipoDano());

        } else if (dVenc.getTipoDano() == TipoDano.BLOQUEIO) {
            danoPostura = Math.max(1, rVenc - rPerd);
            perdedor.receberDano(0, danoPostura, TipoDano.CONTUSAO);

        } else if (dVenc.getTipoDano() == TipoDano.ESQUIVA) {
            int novaPostura = Math.min(vencedor.getPosturaMax(), vencedor.getPosturaAtual() + rVenc);
            vencedor.setPosturaAtual(novaPostura);
        }

        registrarNoHistorico(vencedor, perdedor, vencedor, pagVencedora, dVenc.getOrdem(), rVenc, rPerd,
                dVenc.getTipoDano(), danoHp, danoPostura, null);
    }

    private void calcularAtaqueUnilateral(DadosVelocidade slotAtacante, ParticipanteCombate defensor) {
        ParticipanteCombate atacante = slotAtacante.getParticipante();
        PaginasCombate pag = slotAtacante.getPaginaEquipada();

        for (DadoPagina d : pag.getDados()) {
            if (!defensor.isVivo())
                break;
            if (isOfensivo(d.getTipoDano())) {
                aplicarUnilateral(atacante, defensor, pag, d);
            }
        }
    }

    private void aplicarUnilateral(ParticipanteCombate atacante, ParticipanteCombate defensor, PaginasCombate pag,
            DadoPagina d) {
        if (!isOfensivo(d.getTipoDano()))
            return;

        int r = d.rolar();
        if (atacante.jaAtivouPassiva("The_Black_Silence")) {
            r = r + 1;
        }

        defensor.receberDano(r, r, d.getTipoDano());

        registrarNoHistorico(atacante, defensor, atacante, pag, d.getOrdem(), r, 0, d.getTipoDano(), r, r, null);

        if (atacante.ganharMoedaEmocao(1)) {
            subiuEmocao.put(atacante, true);
        }
        if (defensor.ganharMoedaEmocao(1)) {
            subiuEmocao.put(defensor, true);
        }
    }

    private boolean isOfensivo(TipoDano tipo) {
        return tipo == TipoDano.CORTE || tipo == TipoDano.PERFURACAO || tipo == TipoDano.CONTUSAO;
    }

    private void registrarNoHistorico(ParticipanteCombate atk, ParticipanteCombate def, ParticipanteCombate venc,
            PaginasCombate pag, int ordem, int rAtk, int rDef, TipoDano tipo,
            int danoHp, int danoPostura, String efeito) {
        historico.add(new HistoricoCombate(0, numeroTurno, combate, atk, def, venc, pag,
                ordem, rAtk, rDef, tipo, danoHp, danoPostura, efeito));
    }

    public List<DadosVelocidade> getSlotsDoParticipante(ParticipanteCombate p) {
        List<DadosVelocidade> lista = new ArrayList<>();
        for (DadosVelocidade s : slotsTurno) {
            if (s.getParticipante() == p) {
                lista.add(s);
            }
        }
        return lista;
    }

    public boolean CombateEncerrado() {
        if (!Danton.isVivo())
            return true;

        for (ParticipanteCombate ini : inimigos) {
            if (ini.isVivo())
                return false;
        }
        return true;
    }

    private void restaurarAlvos(DadosVelocidade slotsDanton) {
        for (DadosVelocidade slotInimigo : slotsTurno) {
            if (slotInimigo.getSlotAlvo() == slotsDanton && alvosOriginais.containsKey(slotInimigo)) {
                slotInimigo.setSlotAlvo(alvosOriginais.remove(slotInimigo));
            }
        }
    }

    public boolean dantonVenceu() {
        return Danton.isVivo() && CombateEncerrado();
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public ParticipanteCombate getJogador() {
        return Danton;
    }

    public Baralho getBaralhoJogador() {
        return baralhoJogador;
    }

    public List<ParticipanteCombate> getInimigos() {
        return inimigos;
    }

    public List<DadosVelocidade> getSlotsTurno() {
        return slotsTurno;
    }

    public List<HistoricoCombate> getHistorico() {
        return historico;
    }

    public void setBaralhoJogador(Baralho novoBaralho) {
        this.baralhoJogador = novoBaralho;
    }
}
