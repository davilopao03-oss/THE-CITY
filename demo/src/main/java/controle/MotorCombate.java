package controle;

import modelo.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

//Comentarios por Davi Lopes

public class MotorCombate {

    private static final Random RNG = new Random();
    // usado para rolagem de dados, SpeedDices, OfensiveDices e DefensiveDices.
    // É static final para não criar um Random novo a cada rolagem.

    private Combate combate;
    // representa a batalha atual e guarda o resultado final

    private ParticipanteCombate Danton;
    // usa o modelo ParticipanteCombate, aqui é para representar o Danton. (HP,
    // Postura, Luz, Nivel de emoção e Resistencias.)

    private Baralho baralhoJogador;
    // controla as cartas na mão atual do jogador

    private List<ParticipanteCombate> inimigos;
    // Lista dos inimigos da luta (neste caso, somente o Roland). Usar List permite
    // suportar mais inimigos no futuro.

    private List<DadosVelocidade> slotsTurno = new ArrayList<>();
    // Guarda TODOS os Dados de Velocidade rolados no turno atual (tanto do Danton
    // quanto do Roland ou outros inimigos).
    // No final do iniciaCena(), essa lista é ordenada do maior valor para o menor
    // para definir quem age primeiro.

    private List<HistoricoCombate> historico = new ArrayList<>();
    // Lista que guarda cada Clash (choque) e cada ataque direto resolvido no turno.
    // A tela (TesteComabateRoland) lê essa lista passo a passo com um Timer para
    // tocar as animações na ordem certa.

    private int numeroTurno = 0;
    // Contador de cenas/turnos da batalha começa em 0 e vira 1 na primeira chamada
    // de iniciaCena().

    private java.util.Map<ParticipanteCombate, Boolean> subiuEmocao = new java.util.HashMap<>();
    // Mapa que guarda se cada participante acabou de subir de Nível de Emoção no
    // turno anterior.
    // Serve para duas coisas:
    // 1: Não dar +1 de Luz normal quando o personagem subiu de nível (porque subir
    // de nível de emoção já enche a Luz toda).
    // 2: Dar compra de carta extra no início do turno seguinte.

    private java.util.Map<DadosVelocidade, DadosVelocidade> alvosOriginais = new java.util.HashMap<>();
    // Mapa usado no redirecionamento de ataques:
    // Chave = dado de velocidade do inimigo; Valor = dado do Danton em que ele
    // estava mirando originalmente.
    // Se você redireciona o Roland com um dado mais rápido e depois cancela a carta
    // com o botão direito,
    // esse Map devolve o alvo original ao dado do Roland.

    private boolean fase2Ativa = false;
    // Marca se o Roland usou a segunda fase dele para ativar a passiva
    // (The_Black_Silence), que so é ativa abaixo de 35 de HP

    public MotorCombate(Combate combate, Baralho baralhoJogador,
            List<ParticipanteCombate> inimigos, ParticipanteCombate Danton) {
        this.combate = combate;
        this.Danton = Danton;
        this.baralhoJogador = baralhoJogador;
        this.inimigos = inimigos;
    }
    // Prepara tudo o que acontece no começo de cada cena/turno antes de o jogador
    // escolher as cartas

    public void iniciaCena() {
        numeroTurno++; // aumenta o turno quando a Cena é começada.
        slotsTurno.clear();// Limpa os dados de velocidade do turno anterior, para que rolem os proximos.
        alvosOriginais.clear();// limpa as direções dos ataques para que Roland escolha novas direções.

        if (numeroTurno == 1) {
            // No primeiro turno, o Danton apenas compra as 4 cartas iniciais do baralho,
            // por isso o metodo comprarMaoInicial();
            baralhoJogador.comprarMaoInicial();
        } else {
            // A partir do turno 2, fica verificando se o Roland entrou na Fase 2.
            for (ParticipanteCombate ini : inimigos) {
                if (ini.isVivo()) {
                    // ativarPassivaRoland retorna true apenas na primeira vez que a passiva dispara
                    if (ini.getHpAtual() < 35 && ini.ativarPassivaRoland("The_Black_Silence")) {
                        ini.setStaggered(false); // Sai do stagger na hora.
                        ini.setPosturaAtual(ini.getPosturaMax()); // toda sua postura é recuperada.
                        ini.setLuzMax(ini.getLuzMax() + 2); // Aumenta o limite de luz em 2.
                        ini.setNivelEmocaoAtual(Math.max(4, ini.getNivelEmocaoAtual())); // Garante que o nivel de
                                                                                         // emoção dele está no 4 ou
                                                                                         // maior.
                        Danton.setLuzMax(Danton.getLuzMax() + 2); // Aumenta também a Luz máxima do Danton em +2 para
                                                                  // ter competição.
                    }
                    if (ini.jaAtivouPassiva("The_Black_Silence")) {
                        fase2Ativa = true;
                    }
                }
            }

            // Recuperação de Stagger.

            Danton.recuperarStagger(); // Se Danton estiver Staggered no turno passado, volta ao normal com postura cheia

            boolean dantonSubiu = subiuEmocao.getOrDefault(Danton, false);
            // Consulta no Map se o Danton subiu de Nível de Emoção no turno passado,
            // se ainda não houver registro dele no Map, retorna false por padrão (evita
            // null para não explodir o codigo.)

            if (!Danton.isStaggered()) {
                if (fase2Ativa) {
                    // Na Fase 2, ganha +5 de Luz por turno, isso aqui por causa na hora de testar, era impossivel rebater com tanta carta igual o Roland, então a abundancia de Luz
                    // Faz com que a luta vire mais um jogo de sorte do que de recurso na ultima parte.
                    Danton.setLuzAtual(Math.min(Danton.getLuzMax(), Danton.getLuzAtual() + 5));
                } else if (!dantonSubiu) {
                    //Agora fora da fase 2 do Roland, o Danton so ganha 1 luz por turno.
                    Danton.setLuzAtual(Math.min(Danton.getLuzMax(), Danton.getLuzAtual() + 1));
                }
                baralhoJogador.comprarDoTurno(dantonSubiu); //Compra uma carta, ou mais caso subiu de nivel de emoção.
                subiuEmocao.put(Danton, false);
            }

             // Recuperação de Stagger e ganho de Luz dos inimigos vivos, mesma coisa so que para inimigos.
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

        // Dados de velocidade do Danton. (quantidade definida pelo Nível de Emoção, 2 normal, e 3 caso seja um nivel de emoção 4 ou maior)
        // RNG.nextInt(6) gera de 0 a 5; somando +1 temos um dado de 1 a 6
        int qtdDadosDanton = Danton.AumentarSlotsEmocao();
        for (int i = 1; i <= qtdDadosDanton; i++) {
            int rolado = RNG.nextInt(6) + 1;
            slotsTurno.add(new DadosVelocidade(slotsTurno.size() + 1, combate, Danton, i, rolado, null, null));
        }

        // Cria e rola os Dados de Velocidade dos inimigos vivos e que não estão em estado de Stagger.
        // Inimigo em estado de Stagger (isStaggered) perde os dados do turno, então caso ele leve Stagger no primeiro dado, os outros 2 não serão usados.
        for (ParticipanteCombate ini : inimigos) {
            if (!ini.isVivo() || ini.isStaggered())
                continue;
            int qtdDadosIni = ini.AumentarSlotsEmocao(); //aumenta de acordo com o nivel de emoção.
            
            int bonusVelocidadeRoland = 0;
            if (ini.jaAtivouPassiva("The_Black_Silence")) {
                bonusVelocidadeRoland = 2; //if para aumentar a velocidade do roland nos dados de velocidade quando ativara fase 2.
            }

        // Cria um Dado de Velocidade para cada slot que o inimigo tem direito no turno atual
        // (começa em i = 1 porque a contagem dos slots do participante é 1, 2, 3 e assim vai.)
        
            for (int i = 1; i <= qtdDadosIni; i++) {
                int rolado = RNG.nextInt(5) + 1 + bonusVelocidadeRoland;
                // Sorteia entere 1 a 5  graças o mais um. se o bonus for ativado ele rola de 3 a 7.
                slotsTurno.add(new DadosVelocidade(slotsTurno.size() + 1, combate, ini, i, rolado, null, null));
                // adiciona o dado na lista do turno com carta equipada e alvo (ambos null)
                // vazios, que serão preenchidos logo em seguida na IA (prepararAcoesInimigos)
            }
        }


        // Ordena todos os Dados de Velocidade do turno do MAIOR para o MENOR valor rolado.
        // Comparator.comparingInt pega o valorRolado de cada dado e .reversed() inverte para ordem decrescente.
        // Isso define a iniciativa do turno: quem tirou número maior age primeiro na cena.
        slotsTurno.sort(Comparator.comparingInt(DadosVelocidade::getValorRolado).reversed());
    }

    // a ação do inimigo atacar o Danton, é o que faz o Roland comprar cartas, escolher quais paginas e usar na luz disponivel a ele.
    //e também sortear qual dado de velocidade do Danton ele vai atacar.
    public void prepararAcoesInimigos(java.util.Map<ParticipanteCombate, Baralho> baralhosInimigos) {
        List<DadosVelocidade> slotsDanton = getSlotsDoParticipante(Danton);
        if (slotsDanton.isEmpty())
            return;
        // Proteção: se o Danton não tiver nenhum dado disponível (por exemplo, se estiver Staggered),
        // o método da return para evitar erro no RNG.nextInt(slotsDanton.size()) lá embaixo


        // Compra de cartas dos inimigos que não estão em Stagger e estão vivos.
        for (ParticipanteCombate ini : inimigos) {
            if (!ini.isVivo() || ini.isStaggered())
                continue; //checa se esta vivo ou em stagger.
            Baralho deckInimigo = baralhosInimigos.get(ini);
            if (deckInimigo == null) continue;

            boolean iniSubiu = subiuEmocao.getOrDefault(ini, false);
            if (numeroTurno == 1) {
                deckInimigo.comprarMaoInicial(); // No turno 1, puxa as 4 cartas iniciais
            } else {
                deckInimigo.comprarDoTurno(iniSubiu);  // Nos demais, compra 1 (ou +1 extra se subiu de emoção)
            }
            subiuEmocao.put(ini, false); // Zera a marcação para não repetir  o bônus do nivel de emoção para a proxima Cena.
        }


         // Percorre todos os Dados de Velocidade do turno procurando os dados que pertencem ao inimigo
        for (DadosVelocidade slotIni : slotsTurno) {
            ParticipanteCombate ini = slotIni.getParticipante();
            if (ini.getTipoEntidade() != TipoEntidade.INIMIGO || !ini.isVivo() || ini.isStaggered())
                continue;
            
            // Busca o baralho específico desse inimigo no Map
            Baralho deckInimigo = baralhosInimigos.get(ini);
            if (deckInimigo == null)
                continue; //caso a minha geneialidade esqueca de colocar baralho no inimigo, ele é ignorado para não dar nullPointerException
            

            // Filtra apenas as cartas da mão cujo custo de Luz cabe na Luz atual do inimigo.
            // Sem esse filtro, a IA poderia tentar jogar cartas de 3 de Luz tendo só 1 de Luz.
            List<PaginasCombate> usaveis = new ArrayList<>();
            for (PaginasCombate pag : deckInimigo.getMao()) {
                if (pag.getCustoLuz() <= ini.getLuzAtual()) {
                    usaveis.add(pag);
                }
            }

            // Se sobrou pelo menos uma carta que possa ser usada, sorteia uma aleatória, desconta a Luz,
            // equipa no dado de velocidade atual e sorteia um dado do Danton para ser o alvo
            if (!usaveis.isEmpty()) {
                PaginasCombate escolhida = usaveis.get(RNG.nextInt(usaveis.size()));
                deckInimigo.usar(escolhida);
                ini.setLuzAtual(ini.getLuzAtual() - escolhida.getCustoLuz());
                slotIni.setPaginaEquipada(escolhida);
                slotIni.setSlotAlvo(slotsDanton.get(RNG.nextInt(slotsDanton.size())));
            }
        }   
    }


    // Chamado pela tela quando o jogador clica em uma carta para equipar no Dado de Velocidade selecionado.
    // Valida todas as regras antes de gastar Luz e aplica o redirecionamento se o dado for mais rápido.
    public boolean equiparPaginaDanton(DadosVelocidade slotsDanton, PaginasCombate pagina, DadosVelocidade slotAlvo) {
        if (slotsDanton == null || pagina == null || slotAlvo == null)
            return false;

        

        // garante que o dado atacante é do Danton e o dado alvo é do inimigo, caso não seja retorna false.
        if (slotsDanton.getParticipante() != Danton)
            return false;

        if (slotAlvo.getParticipante() == Danton)
            return false;

        // Calcula a Luz disponível. Se esse dado já tinha uma carta equipada antes, devolve o custo dela
        // na conta para permitir trocar uma carta por outra sem perder a Luz da carta anterior.
        int luzDisponivel = Danton.getLuzAtual();
        if (slotsDanton.getPaginaEquipada() != null) {
            luzDisponivel += slotsDanton.getPaginaEquipada().getCustoLuz();
        }

        if (pagina.getCustoLuz() > luzDisponivel) {
            return false;
        } //checa se o custo é maior do que a luz disponivel.

        // Conta quantas cópias dessa mesma carta existem na mão do Danton (naMao)
        // e quantas já estão equipadas nos outros dados (jaEquipadas).
        // Se jaEquipadas >= naMao, bloqueia para o jogador não clonar uma carta única em dois dados.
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
        }


        // Se esse dado do Danton já estava redirecionando algum dado do inimigo antes de trocar de carta,
        // devolve o alvo original ao inimigo antes de configurar o novo alvo.
        restaurarAlvos(slotsDanton);


        // Regra de redirecionamento:
        // Se o dado do Danton rolou velocidade MAIOR que o dado alvo do Roland, o dado do Danton
        // intercepta e puxa o ataque do Roland para dar Clash contra ele, naquele dado especifico.
        // O alvo antigo do Roland fica salvo no Map 'alvosOriginais' caso o jogador cancele depois.
        if (slotsDanton.getValorRolado() > slotAlvo.getValorRolado() && slotAlvo.getPaginaEquipada() != null) {
            if (!alvosOriginais.containsKey(slotAlvo)) {
                alvosOriginais.put(slotAlvo, slotAlvo.getSlotAlvo());
            }
            slotAlvo.setSlotAlvo(slotsDanton);
        }

        Danton.setLuzAtual(luzDisponivel - pagina.getCustoLuz());
        slotsDanton.setPaginaEquipada(pagina);
        slotsDanton.setSlotAlvo(slotAlvo);
        return true;
    }


    // Chamado quando o jogador clica com o botão direito em cima de um Dado de Velocidade do Danton ele
    // desfaz o evento de  redirecionamento, devolve a Luz gasta e limpa a carta equipada no dado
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


    // É o coração da resolução do turno, roda quando o jogador aperta "Iniciar Cena".
    // Executa todos os dados na ordem de velocidade (maior -> menor) e preenche 'historico' para tocar a animação.
    public void comecarCena() {
        historico.clear();
        List<DadosVelocidade> jaEscolhido = new ArrayList<>();
        // Guarda os dados que já agiram neste turno
        int usadasDanton = 0;

        // Tira definitivamente da mão do Danton todas as páginas que ficaram equipadas nos dados
        for (DadosVelocidade s : getSlotsDoParticipante(Danton)) {
            if (s.getPaginaEquipada() != null) {
                baralhoJogador.usar(s.getPaginaEquipada());
                usadasDanton++;
            }
        }

        // Bônus de Nível de Emoção máximo (5+). como o jogador passa a ter 3 dados,
        // usar 2 ou mais cartas no turno concede +1 compra extra para não ficar sem mão e o jogo ficar sem graça.
        if (Danton.getNivelEmocaoAtual() >= 5 && usadasDanton >= 2) {
            baralhoJogador.comprar(1);
        }


        // Percorre a lista já ordenada por velocidade (do maior valor para o menor)
        for (DadosVelocidade slot : slotsTurno) {
            if (jaEscolhido.contains(slot))
                continue; // Se esse dado já participou de um Clash puxado por um dado mais rápido, pula
            if (!slot.getParticipante().isVivo() || slot.getParticipante().isStaggered())
                continue; // Se o dono do dado morreu ou sofreu Stagger no meio do turno, perde os dados restantes
            if (slot.getPaginaEquipada() == null || slot.getSlotAlvo() == null)
                continue; // Ignora dados deixados vazios sem carta equipada

            DadosVelocidade alvo = slot.getSlotAlvo();
            ParticipanteCombate p2 = alvo.getParticipante();

            if (!p2.isVivo())
                continue; // Se o dono do dado alvo já morreu antes nesse mesmo turno, pula esse ataque


            // Define se ocorre um Clash ou um ataque direto:
            // alvo.getPaginaEquipada() != null -> o dado alvo precisa ter uma carta equipada para se defender.

            // (alvo.getSlotAlvo() == slot || slot.getValorRolado() > alvo.getValorRolado()) -> os dois miraram
            // um no outro OU este dado é mais rápido e puxou/redirecionou o ataque do inimigo.

            // !jaEscolhido.contains(alvo) -> o dado alvo ainda não foi gasto em outro Clash neste turno

            // !p2.isStaggered() -> quem está atordoado (Stagger) não consegue entrar em Clash e toma dano direto
            boolean isClash = (alvo.getPaginaEquipada() != null
                    && (alvo.getSlotAlvo() == slot || slot.getValorRolado() > alvo.getValorRolado())
                    && !jaEscolhido.contains(alvo) && !p2.isStaggered());

            if (isClash) {
                jaEscolhido.add(slot);
                jaEscolhido.add(alvo);  // Marca os dois dados como usados para o dado alvo não agir de novo depois
                alvo.setSlotAlvo(slot); // Garante que o alvo aponte de volta para este dado no redirecionamento
                calcularClash(slot, alvo);
            } else {
                // Ataque Unilateral: o dado alvo estava vazio, já gasto ou Staggered, então bate direto
                jaEscolhido.add(slot);
                calcularAtaqueUnilateral(slot, p2);
            }
            if (CombateEncerrado())
                // Interrompe o loop da cena na hora se o Roland perde ou o Danton.
                break;
         }

        // Se a luta acabou neste turno, grava no objeto Combate se o Danton venceu (true) ou perdeu (false)
        if (CombateEncerrado() && combate != null) {
            combate.setResultado(dantonVenceu());
        }
    }



    // Resolve o Clash dado por dado entre duas paginas em um clash  usando dois índices (idx1 e idx2)

    private void calcularClash(DadosVelocidade s1, DadosVelocidade s2) {
        ParticipanteCombate p1 = s1.getParticipante();
        ParticipanteCombate p2 = s2.getParticipante();
        PaginasCombate pag1 = s1.getPaginaEquipada();
        PaginasCombate pag2 = s2.getPaginaEquipada();

        List<DadoPagina> dados1 = pag1.getDados();
        List<DadoPagina> dados2 = pag2.getDados();
        int idx1 = 0, idx2 = 0;


        // Continua enquanto ainda existir pelo menos um dado sobrando em uma das duas páginas
        while (idx1 < dados1.size() || idx2 < dados2.size()) {
            if (!p1.isVivo() || !p2.isVivo())
                break;

            // Se a página de p1 tinha menos dados e acabou antes, os dados que sobraram na página de p2
            // acertam p1 sem oposição como ataque unilateral (apenas dados ofensivos causam dano)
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

            // Rola o valor aleatório entre valorMin e valorMax de cada dado.
            // Se a passiva The_Black_Silence estiver ativa, soma +1 em todos os dados ofensivos.
            int r1 = d1.rolar();

            if (p1.jaAtivouPassiva("The_Black_Silence") && isOfensivo(d1.getTipoDano())) {
                r1 = r1 + 1;
            }

            int r2 = d2.rolar();

            if (p2.jaAtivouPassiva("The_Black_Silence") && isOfensivo(d2.getTipoDano())) {
                r2 = r2 + 1;
            }


            // Cada Clash concede 1 Moeda de Emoção para ambos os participantes.
            // Se ganharMoedaEmocao retornar true, significa que o lutador subiu de Nível de Emoção agora.
            if (p1.ganharMoedaEmocao(1)) {
                subiuEmocao.put(p1, true);
            }
            if (p2.ganharMoedaEmocao(1)) {
                subiuEmocao.put(p2, true);
            }

            if (r1 > r2) {
                calcularVitoriaDado(p1, p2, pag1, d1, r1, d2, r2);
                idx2++; // O dado que perdeu é SEMPRE consumido
                // Regra da Esquiva: se um dado de ESQUIVA vence um dado ofensivo, ele NÃO avança o índice
                // e é reutilizado contra o próximo dado da página inimiga, a não ser que perca o Clash, dai sim é consumido.

                if (!(d1.getTipoDano() == TipoDano.ESQUIVA && isOfensivo(d2.getTipoDano()))) {
                    idx1++;
                }
                //bom anotar, o ! no inicio do if é para checar se o dado é de ESQUIVA, dai não avança o indice.

            } else if (r2 > r1) {
                calcularVitoriaDado(p2, p1, pag2, d2, r2, d1, r1);
                idx1++;
                if (!(d2.getTipoDano() == TipoDano.ESQUIVA && isOfensivo(d1.getTipoDano()))) {
                    idx2++;
                }
            } else {
                // Empate (r1 == r2): ambos os dados se anulam com 0 de dano e os dois avançam
                registrarNoHistorico(p1, p2, null, pag1, d1.getOrdem(), r1, r2, d1.getTipoDano(), 0, 0, "Empate");
                idx1++;
                idx2++;
            }
        }
    }

     // Aplica o resultado mecânico do dado vencedor dependendo do tipo dele (Ofensivo, Bloqueio ou Esquiva)
    private void calcularVitoriaDado(ParticipanteCombate vencedor, ParticipanteCombate perdedor,
            PaginasCombate pagVencedora, DadoPagina dVenc, int rVenc, DadoPagina dPerd, int rPerd) {

        int danoHp = 0;
        int danoPostura = 0;

        if (isOfensivo(dVenc.getTipoDano())) {
            // Se o dado perdedor era BLOQUEIO, ele ainda reduz o dano recebido pelo valor que rolou
            if (dPerd.getTipoDano() == TipoDano.BLOQUEIO) {
                danoHp = Math.max(0, rVenc - rPerd);
                danoPostura = danoHp;
            } else {
                danoHp = rVenc;
                danoPostura = rVenc;
            }
            // receberDano aplica os multiplicadores de resistência (0.8x, 1.0x, 1.2x) e dobra em 2.0x estiver Staggered
            perdedor.receberDano(danoHp, danoPostura, dVenc.getTipoDano());

        } else if (dVenc.getTipoDano() == TipoDano.BLOQUEIO) {  
            // Bloqueio vencedor devolve impacto na Postura do atacante (mínimo de 1 de dano).
            // Passamos TipoDano.CONTUSAO porque receberDano exige um dos 3 tipos físicos da tabela
            // de Resistencias (BLOQUEIO não tem multiplicador próprio) e o impacto equivale a contusão.
            danoPostura = Math.max(1, rVenc - rPerd);
            perdedor.receberDano(0, danoPostura, TipoDano.CONTUSAO);

        } else if (dVenc.getTipoDano() == TipoDano.ESQUIVA) {
            // Esquiva vencedora recupera a barra de Postura do vencedor pelo valor rolado (limitada ao máximo)
            int novaPostura = Math.min(vencedor.getPosturaMax(), vencedor.getPosturaAtual() + rVenc);
            vencedor.setPosturaAtual(novaPostura);
        }

        registrarNoHistorico(vencedor, perdedor, vencedor, pagVencedora, dVenc.getOrdem(), rVenc, rPerd,
        dVenc.getTipoDano(), danoHp, danoPostura, null);
    }

    // Percorre todos os dados de uma página quando não houve Clash; apenas dados ofensivos atacam, porque não faria
    // sentido voçe bloquear o ár ou tentar esquivar de nada.
    private void calcularAtaqueUnilateral(DadosVelocidade slotAtacante, ParticipanteCombate defensor) {
        ParticipanteCombate atacante = slotAtacante.getParticipante(); //pega a pagina escolhida
        PaginasCombate pag = slotAtacante.getPaginaEquipada(); // pega o slote escolhido

        for (DadoPagina d : pag.getDados()) {
            if (!defensor.isVivo())
                break;
            if (isOfensivo(d.getTipoDano())) {
                aplicarUnilateral(atacante, defensor, pag, d);
            }
        }
    }

    // Rola somente dados ofensivos sem oposição, aplica dano direto e concede Moedas de Emoção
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


    // Verifica se o dado é de ataque físico (Corte, Perfuração ou Contusão)
    private boolean isOfensivo(TipoDano tipo) {
        return tipo == TipoDano.CORTE || tipo == TipoDano.PERFURACAO || tipo == TipoDano.CONTUSAO;
    }


     // Grava o evento resolvido na lista 'historico' para a tela animar na sequência
    private void registrarNoHistorico(ParticipanteCombate atk, ParticipanteCombate def, ParticipanteCombate venc,
            PaginasCombate pag, int ordem, int rAtk, int rDef, TipoDano tipo,
            int danoHp, int danoPostura, String efeito) {
        historico.add(new HistoricoCombate(0, numeroTurno, combate, atk, def, venc, pag,
                ordem, rAtk, rDef, tipo, danoHp, danoPostura, efeito));
    }


    // Filtra a lista geral 'slotsTurno' e devolve apenas os Dados de Velocidade do participante pedido
    public List<DadosVelocidade> getSlotsDoParticipante(ParticipanteCombate p) {
        List<DadosVelocidade> lista = new ArrayList<>();
        for (DadosVelocidade s : slotsTurno) {
            if (s.getParticipante() == p) {
                lista.add(s);
            }
        }
        return lista;
    }


     // Retorna true se o Danton morreu ou se todos os inimigos já foram derrotados ou mortos caso eu decida.
    public boolean CombateEncerrado() {
        if (!Danton.isVivo())
            return true;

        for (ParticipanteCombate ini : inimigos) {
            if (ini.isVivo())
                return false;
        }
        return true;
    }


    // Devolve o alvo original a qualquer dado inimigo que tenha sido redirecionado para 'slotsDanton'
    private void restaurarAlvos(DadosVelocidade slotsDanton) {
        for (DadosVelocidade slotInimigo : slotsTurno) {
            if (slotInimigo.getSlotAlvo() == slotsDanton && alvosOriginais.containsKey(slotInimigo)) {
                slotInimigo.setSlotAlvo(alvosOriginais.remove(slotInimigo));
            }
        }
    }

    // Retorna true apenas se a luta acabou e o Danton sobreviveu
    public boolean dantonVenceu() {
        return Danton.isVivo() && CombateEncerrado();
    }

    // Getters e Setters usados por TesteComabateRoland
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
