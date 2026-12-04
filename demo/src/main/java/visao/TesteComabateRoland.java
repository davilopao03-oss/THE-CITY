package visao;

import controle.MotorCombate;
import dao.DantonDAO;
import dao.InimigoDAO;
import dao.PaginaCombateDAO;
import modelo.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class TesteComabateRoland extends JPanel {

    private MotorCombate motor; // o coração das regras da batalha, mostrado anteriormente (ou não depende da ordem que mostrei).
    private ParticipanteCombate danton; //  Estado atual do jogador na luta (HP, postura, nivel de emoção, etc)
    private ParticipanteCombate roland; // mesma coisa do anterior so que para o Roland
    private Map<ParticipanteCombate, Baralho> baralhosInimigos = new HashMap<>(); // Guarda o baralho de cada inimigo da luta, coloquei pre-feito para demonstração
    //mas no futuro o jogador podera escolher o baralho do Danton.

    // Guardam qual Dado de Velocidade do Danton está selecionado (amarelo) e qual dado do Roland é o alvo (laranja)
    //isso ajuda a compreender o que está acontecendo na luta em si, eu planejo colocar uma seta apotando nos dados no futuro em vez disso.
    private DadosVelocidade slotDantonSelecionado;
    private DadosVelocidade slotAlvoSelecionado;

    // Lista que guarda todos os JLabels dinâmicos do turno (luzes, dados de velocidade, números de alvo e cartas da mão)
    // para que o mostrarItems() consiga apagar e redesenhar todos eles a cada atualização sem duplicar na tela
    private List<JLabel> mostrarItems = new ArrayList<>();

    //ImageIcons e Jlabels usado pelo mostraritems.
    private ImageIcon iconSpeedDice;
    private ImageIcon iconOfensiveDice;
    private ImageIcon iconDefensiveDice;
    private ImageIcon iconLightAtiva;
    private ImageIcon iconLightApagada;
    private JLabel lblFundo;
    private JLabel lblDantonIdle, lblDantonBlock, lblDantonEvade, lblDantonSlash, lblDantonPierce, lblDantonDamaged, lblDantonMoving;
    private JLabel lblRolandIdle, lblRolandSlash, lblRolandPierce, lblRolandBlunt, lblRolandMoving, lblRolandBlocking, lblRolandDamaged, lblRolandEvade;
    private JLabel lblDantonEmocao, lblDantonHp, lblDantonStagger, lblRolandEmocao, lblRolandHp, lblRolandStagger;
    private JLabel lblPreviewFundo, lblPreviewCartaImg, lblPreviewDados, lblPreviewTexto;


    private int indiceClash = 0;  // usado pelo Timer para percorrer cada Clash da lista do HistoricoCombate

    private Clip musicaLuta; // Controla o áudio da trilha sonora da batalha

    private int musicaAtual = 0; // Guarda qual faixa está tocando (1 = Keter, 2 = RatFight, 3 = RolandFight) para não reiniciar à toa

    private boolean trocouDeckFase2 = false; // Garante que a troca para os baralhos da Fase 2 aconteça apenas uma vez

    // algums ImageIcons estão em private por causa do encapsulamento, mantêm o estado visual da tela protegido de outras classes
    // e permitem que todos os métodos da luta (mostrarItems, mostrarPreview, executarCena) acessem e
    // reutilizem os mesmos ícones, sprites e labels sem precisar recarregar imagens do disco a cada turno.

    public TesteComabateRoland() {
        setLayout(null); // Posicionamento absoluto (x, y, largura, altura) para encaixar sprites e HUDs com precisão e facilitar minha vida de programador.
        setBackground(Color.BLACK);

        CaixaDialogo caixaDialogo = new CaixaDialogo(this); //carrega a caixa de dialogo que sera usada antes da luta, já que todo combate é para ser ligado
        // a um dialogo

        // background da luta
        ImageIcon backgroundLutaEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandbattle.png"));
        Image fundoImg = backgroundLutaEmSi.getImage().getScaledInstance(1280, 720, Image.SCALE_FAST);
        lblFundo = new JLabel(new ImageIcon(fundoImg));
        lblFundo.setBounds(0, 0, 1280, 720);
        lblFundo.setLayout(null);  


        // usamos -1 na largura para o Java calcular a largura proporcional automaticamente
        // mantendo a altura fixa em 180px sem esticar nem esmagar nenhum sprite de ataque ou esquiva
        // Sprites do Danton
        ImageIcon DantonIdleEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonIdle.png"));
        Image DantonIdleImg = DantonIdleEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonIdle = new JLabel(new ImageIcon(DantonIdleImg));
        lblDantonIdle.setBounds(230, 260, 260, 260);

        ImageIcon DantonBlockEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonSlash.png"));
        Image DantonBlockImg = DantonBlockEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonBlock = new JLabel(new ImageIcon(DantonBlockImg));
        lblDantonBlock.setBounds(230, 260, 260, 260);
        lblDantonBlock.setVisible(false);

        ImageIcon DantonEvadeEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonEvade.png"));
        Image DantonEvadeImg = DantonEvadeEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonEvade = new JLabel(new ImageIcon(DantonEvadeImg));
        lblDantonEvade.setBounds(230, 260, 260, 260);
        lblDantonEvade.setVisible(false);

        ImageIcon DantonSlashEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonSlash.png"));
        Image DantonSlashImg = DantonSlashEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonSlash = new JLabel(new ImageIcon(DantonSlashImg));
        lblDantonSlash.setBounds(230, 260, 260, 260);
        lblDantonSlash.setVisible(false);

        ImageIcon DantonPierceEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonPierce.png"));
        Image DantonPierceImg = DantonPierceEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonPierce = new JLabel(new ImageIcon(DantonPierceImg));
        lblDantonPierce.setBounds(230, 260, 260, 260);
        lblDantonPierce.setVisible(false);

        ImageIcon DantonDamagedEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonHit.png"));
        Image DantonDamagedImg = DantonDamagedEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonDamaged = new JLabel(new ImageIcon(DantonDamagedImg));
        lblDantonDamaged.setBounds(230, 260, 260, 260);
        lblDantonDamaged.setVisible(false);

        ImageIcon DantonMovingEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonMoving.png"));
        Image DantonMovingImg = DantonMovingEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblDantonMoving = new JLabel(new ImageIcon(DantonMovingImg));
        lblDantonMoving.setBounds(230, 260, 260, 260);
        lblDantonMoving.setVisible(false);

        // Sprite do Roland
        // O motivo de usar -1 para largura é o mesmo motivo pelos sprites do Danton
        ImageIcon RolandIdleEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandIdle.png"));
        Image RolandIdleImg = RolandIdleEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandIdle = new JLabel(new ImageIcon(RolandIdleImg));
        lblRolandIdle.setBounds(810, 250, 260, 260);

        ImageIcon RolandSlashEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandSlash.png"));
        Image RolandSlashImg = RolandSlashEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandSlash = new JLabel(new ImageIcon(RolandSlashImg));
        lblRolandSlash.setBounds(810, 250, 260, 260);
        lblRolandSlash.setVisible(false);

        ImageIcon RolandPierceEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandPierce.png"));
        Image RolandPierceImg = RolandPierceEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandPierce = new JLabel(new ImageIcon(RolandPierceImg));
        lblRolandPierce.setBounds(810, 250, 260, 260);
        lblRolandPierce.setVisible(false);

        ImageIcon RolandBluntEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandBlunt.png"));
        Image RolandBluntImg = RolandBluntEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandBlunt = new JLabel(new ImageIcon(RolandBluntImg));
        lblRolandBlunt.setBounds(810, 250, 260, 260);
        lblRolandBlunt.setVisible(false);

        ImageIcon RolandMovingEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandMoving.png"));
        Image RolandMovingImg = RolandMovingEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandMoving = new JLabel(new ImageIcon(RolandMovingImg));
        lblRolandMoving.setBounds(810, 250, 260, 260);
        lblRolandMoving.setVisible(false);

        ImageIcon RolandBlockingEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandBlock.png"));
        Image RolandBlockingImg = RolandBlockingEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandBlocking = new JLabel(new ImageIcon(RolandBlockingImg));
        lblRolandBlocking.setBounds(810, 250, 260, 260);
        lblRolandBlocking.setVisible(false);

        ImageIcon RolandDamagedEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandHurt.png"));
        Image RolandDamagedImg = RolandDamagedEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandDamaged = new JLabel(new ImageIcon(RolandDamagedImg));
        lblRolandDamaged.setBounds(810, 250, 260, 260);
        lblRolandDamaged.setVisible(false);

        ImageIcon RolandEvadeEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandEvade.png"));
        Image RolandEvadeImg = RolandEvadeEmSi.getImage().getScaledInstance(-1, 180, Image.SCALE_FAST);
        lblRolandEvade = new JLabel(new ImageIcon(RolandEvadeImg));
        lblRolandEvade.setBounds(810, 250, 260, 260);
        lblRolandEvade.setVisible(false);

        // preview dos clashes
        JLabel lblDadoClashDanton = new JLabel("", iconOfensiveDice, SwingConstants.CENTER);
        lblDadoClashDanton.setBounds(530, 270, 60, 60);
        lblDadoClashDanton.setHorizontalTextPosition(SwingConstants.CENTER);
        lblDadoClashDanton.setVerticalTextPosition(SwingConstants.CENTER);
        lblDadoClashDanton.setForeground(Color.WHITE);
        lblDadoClashDanton.setVisible(false);

        JLabel lblDadoClashRoland = new JLabel("", iconOfensiveDice, SwingConstants.CENTER);
        lblDadoClashRoland.setBounds(690, 270, 60, 60);
        lblDadoClashRoland.setHorizontalTextPosition(SwingConstants.CENTER);
        lblDadoClashRoland.setVerticalTextPosition(SwingConstants.CENTER);
        lblDadoClashRoland.setForeground(Color.WHITE);
        lblDadoClashRoland.setVisible(false);


        // Botão no topo-centro da tela que que executa o executarCena ao ser clicado.
        // Usamos JLabel + MouseListener em vez de JButton para exibir apenas a arte PNG que eu fiz no pixelorama
        // sem a borda/fundo cinza padrão do Swing e sem roubar o foco do teclado da janela.
        // O HAND_CURSOR mantém o feedback visual de botão clicável ao passar o mouse.
        ImageIcon IniciarCenaEmSi = new ImageIcon(getClass().getResource("/Imagens/IniciarCena.png"));
        Image IniciarCenaImg = IniciarCenaEmSi.getImage().getScaledInstance(220, 60, Image.SCALE_FAST);
        JLabel lblIniciarCena = new JLabel(new ImageIcon(IniciarCenaImg));
        lblIniciarCena.setBounds(530, 25, 220, 60);
        lblIniciarCena.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblIniciarCena.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                executarCena(caixaDialogo, lblIniciarCena, lblDadoClashDanton, lblDadoClashRoland);
            }
        });

        // HUDs laterais e painel de preview das cartas
        ImageIcon HudDantonEmSi = new ImageIcon(getClass().getResource("/Imagens/DantonPreview.png"));
        Image HudDImg = HudDantonEmSi.getImage().getScaledInstance(880, 495, Image.SCALE_FAST);
        JLabel lblHudD = new JLabel(new ImageIcon(HudDImg));
        lblHudD.setBounds(0, 0, 880, 495);

        ImageIcon HudRolandEmSi = new ImageIcon(getClass().getResource("/Imagens/RolandPreview.png"));
        Image HudRImg = HudRolandEmSi.getImage().getScaledInstance(880, 495, Image.SCALE_FAST);
        JLabel lblHudR = new JLabel(new ImageIcon(HudRImg));
        lblHudR.setBounds(400, 0, 880, 495);

        ImageIcon PreViewEmSi = new ImageIcon(getClass().getResource("/Imagens/PagePreView.png"));
        Image PreViewImg = PreViewEmSi.getImage().getScaledInstance(360, 200, Image.SCALE_FAST);
        lblPreviewFundo = new JLabel(new ImageIcon(PreViewImg));
        lblPreviewFundo.setBounds(20, 305, 360, 200);
        lblPreviewFundo.setLayout(null);
        lblPreviewFundo.setVisible(false);

        // Carrega os ícones reutilizáveis (Dados de Velocidade, Dados de Ação e Luz)

        ImageIcon SpeedDiceEmSi = new ImageIcon(getClass().getResource("/Imagens/DiceSpeed.png"));
        iconSpeedDice = new ImageIcon(SpeedDiceEmSi.getImage().getScaledInstance(48, 48, Image.SCALE_FAST));

        ImageIcon OfensiveDiceEmSi = new ImageIcon(getClass().getResource("/Imagens/DiceOfensivo.png"));
        iconOfensiveDice = new ImageIcon(OfensiveDiceEmSi.getImage().getScaledInstance(36, 36, Image.SCALE_FAST));

        ImageIcon DefensiveDiceEmSi = new ImageIcon(getClass().getResource("/Imagens/DiceDefensivo.png"));
        iconDefensiveDice = new ImageIcon(DefensiveDiceEmSi.getImage().getScaledInstance(36, 36, Image.SCALE_FAST));

        ImageIcon LightAtivaEmSi = new ImageIcon(getClass().getResource("/Imagens/LuzAcesa.png"));
        iconLightAtiva = new ImageIcon(LightAtivaEmSi.getImage().getScaledInstance(28, 32, Image.SCALE_FAST));

        ImageIcon LightApagadaEmSi = new ImageIcon(getClass().getResource("/Imagens/LuzApagada.png"));
        iconLightApagada = new ImageIcon(LightApagadaEmSi.getImage().getScaledInstance(28, 32, Image.SCALE_FAST));


        // Labels numéricos dos status de Danton (esquerda) e Roland (direita)
        lblDantonEmocao = new JLabel("0");
        lblDantonEmocao.setBounds(150, 162, 46, 46);
        lblDantonEmocao.setForeground(Color.BLACK);
        lblDantonEmocao.setFont(new Font("Serif", Font.BOLD, 40));
        // Usamos "Serif" (fonte lógica nativa do Java) em vez de importar um arquivo .ttf externo
        // para garantir que o número renderize igual em qualquer PC (sem risco de erro de fonte ausente)
        // e que combine com o estilo clássico da interface, e eu acho desnecessario colocar uma fonte em apenas numeros.

        lblDantonHp = new JLabel("100/100");
        lblDantonHp.setBounds(50, 155, 105, 22);
        lblDantonHp.setForeground(Color.RED);

        lblDantonStagger = new JLabel("50/50");
        lblDantonStagger.setBounds(50, 160, 130, 60);
        lblDantonStagger.setForeground(Color.YELLOW);

        lblRolandEmocao = new JLabel("0");
        lblRolandEmocao.setBounds(1110, 162, 46, 46);
        lblRolandEmocao.setForeground(Color.BLACK);
        lblRolandEmocao.setFont(new Font("Serif", Font.BOLD, 40));

        lblRolandHp = new JLabel("100/100");
        lblRolandHp.setBounds(1200, 155, 105, 22);
        lblRolandHp.setForeground(Color.RED);

        lblRolandStagger = new JLabel("65/65");
        lblRolandStagger.setBounds(1200, 160, 130, 60);
        lblRolandStagger.setForeground(Color.YELLOW);

        lblPreviewCartaImg = new JLabel();
        lblPreviewCartaImg.setBounds(12, 12, 115, 176);

        lblPreviewDados = new JLabel();
        lblPreviewDados.setBounds(138, 12, 210, 105);
        lblPreviewDados.setForeground(Color.WHITE);
        lblPreviewDados.setVerticalAlignment(SwingConstants.TOP);

        lblPreviewTexto = new JLabel();
        lblPreviewTexto.setBounds(138, 124, 210, 64);
        lblPreviewTexto.setForeground(Color.BLACK);
        lblPreviewTexto.setVerticalAlignment(SwingConstants.TOP);

        // Adiciona todos os componentes no painel principal
        lblPreviewFundo.add(lblPreviewCartaImg);
        lblPreviewFundo.add(lblPreviewDados);
        lblPreviewFundo.add(lblPreviewTexto);
        lblFundo.add(lblPreviewFundo);
        lblFundo.add(lblDadoClashDanton);
        lblFundo.add(lblDadoClashRoland);
        lblFundo.add(lblDantonEmocao);
        lblFundo.add(lblDantonHp);
        lblFundo.add(lblDantonStagger);
        lblFundo.add(lblRolandEmocao);
        lblFundo.add(lblRolandHp);
        lblFundo.add(lblRolandStagger);
        lblFundo.add(lblIniciarCena);
        lblFundo.add(lblHudD);
        lblFundo.add(lblHudR);
        lblFundo.add(lblDantonIdle);
        lblFundo.add(lblDantonBlock);
        lblFundo.add(lblDantonEvade);
        lblFundo.add(lblDantonSlash);
        lblFundo.add(lblDantonPierce);
        lblFundo.add(lblDantonDamaged);
        lblFundo.add(lblDantonMoving);
        lblFundo.add(lblRolandIdle);
        lblFundo.add(lblRolandSlash);
        lblFundo.add(lblRolandPierce);
        lblFundo.add(lblRolandBlunt);
        lblFundo.add(lblRolandMoving);
        lblFundo.add(lblRolandBlocking);
        lblFundo.add(lblRolandDamaged);
        lblFundo.add(lblRolandEvade);
        add(lblFundo);
        atualizarMusica(); // Inicia a primeira música

         // Exibe o diálogo de abertura; quando o jogador fecha a fala, carrega o banco e inicia o turno 1
        Npc Carmen = new Npc(1, "???", null);
        List<Dialogo> falaInicial = List.of(
                new Dialogo(1, "Boa sorte, talvez precise.", Carmen));

        caixaDialogo.iniciar(falaInicial, new Color(220, 45, 45), () -> {
            carregarCombate();
            iniciarCena();
        });
    }

    // Busca Danton, Roland e as páginas de combate do banco MySQL, configura as resistências,
    // monta os decks de 9 cartas de cada lutador e inicializa o MotorCombate
    private void carregarCombate() {
        try {

            // Busca os dados base do Danton no MySQL através do DantonDAO.
            // O fallback (if dBanco == null) garante que a luta ainda rode com valores padrão
            // mesmo se o banco estiver vazio ou falhar na hora da apresentação caso minha sorte for miseravel no momento.
            Combate combate = new Combate(1, false, null);
            Danton dBanco = null;
            List<Danton> listaDanton = new DantonDAO().listarTodos();
            if (!listaDanton.isEmpty()) {
                dBanco = listaDanton.get(0);
            }

            if (dBanco == null) {
                dBanco = new Danton();
                dBanco.setIdDanton(1);
                dBanco.setHpMax(100);
                dBanco.setLuzMax(5);
                dBanco.setPosturaMax(50);
            }


            // Configura os multiplicadores de resistência do Danton (HP e Postura)
            // 0.8f = recebe 80% do dano (resistente a Corte)
            // 1.2f = recebe 120% do dano (vulnerável a Perfuração)
            // 1.0f = dano normal (Contusão)
            // as do Roland estão no banco de dados
            dBanco.getResistencias().setHp(TipoDano.CORTE, 0.8f);
            dBanco.getResistencias().setStagger(TipoDano.CORTE, 0.8f);
            dBanco.getResistencias().setHp(TipoDano.PERFURACAO, 1.2f);
            dBanco.getResistencias().setStagger(TipoDano.PERFURACAO, 1.2f);
            dBanco.getResistencias().setHp(TipoDano.CONTUSAO, 1.0f);
            dBanco.getResistencias().setStagger(TipoDano.CONTUSAO, 1.0f);

            // Converte o Danton do banco em um ParticipanteCombate (que guarda HP atual, Luz atual e moedas de emoção)
            danton = ParticipanteCombate.deDanton(1, combate, dBanco);


            // Busca o Roland (id 1) no banco já trazendo suas resistências e a passiva "The_Black_Silence"
            Inimigo rBanco = new InimigoDAO().buscarPorId(1);

                if (rBanco == null) {
                    rBanco = new Inimigo();
                    rBanco.setIdInimigo(1);
                    rBanco.setNome("Roland");
                    rBanco.setHpMax(100);
                    rBanco.setLuzMax(5);
                    rBanco.setPostura(65);
                }
            
            roland = ParticipanteCombate.deInimigo(2, combate, rBanco);
            

            // Carrega todas as páginas de combate do banco e indexa em um Map<Integer, PaginasCombate>
            // usando o idPagina como chave. Isso evita ter que fazer um SELECT no banco para cada carta do deck, o que gastaria muito processamento.
            List<PaginasCombate> todas = new PaginaCombateDAO().listarTodas();
            Map<Integer, PaginasCombate> porId = new HashMap<>();
            for (int i = 0; i < todas.size(); i++) {
                PaginasCombate p = todas.get(i);
                porId.put(p.getIdPagina(), p);
            }

            // Monta o baralho inicial de 9 cartas do Danton buscando pelos IDs no Map 'porId'
            List<PaginasCombate> deckDanton = new ArrayList<>();
            List<Integer> idsDanton = List.of(1, 1, 2, 2, 3, 4, 5, 6, 6);
            for (int i = 0; i < idsDanton.size(); i++) {
                int id = idsDanton.get(i);
                if (porId.containsKey(id)) {
                    deckDanton.add(porId.get(id));
                }
            }

            // Monta o baralho inicial de 9 cartas do Roland (a Durandal ID 10 entra apenas na Fase 2)
            List<PaginasCombate> deckRoland = new ArrayList<>();
            List<Integer> idsRoland = List.of(1, 1, 2, 2, 3, 3, 4, 8, 9);
            for (int i = 0; i < idsRoland.size(); i++) {
                int id = idsRoland.get(i);
                if (porId.containsKey(id)) {
                    deckRoland.add(porId.get(id));
                }
            }

            // Liga o baralho do Roland no Map de inimigos e inicializa o MotorCombate com tudo pronto
            baralhosInimigos.put(roland, new Baralho(deckRoland));
            motor = new MotorCombate(combate, new Baralho(deckDanton), List.of(roland), danton);
        } catch (Exception e) {
            System.out.println("Erro ao carregar combate: " + e.getMessage()); //messagem de erro
        }
    }


    // Inicia um novo turno. manda o MotorCombate rolar velocidades e preparar a IA do Roland,
    // seleciona por padrão o primeiro dado do Danton e o primeiro dado do Roland como alvo e redesenha a tela
    private void iniciarCena() {
        motor.iniciaCena();
        motor.prepararAcoesInimigos(baralhosInimigos);

        List<DadosVelocidade> slotsD = motor.getSlotsDoParticipante(danton);
        List<DadosVelocidade> slotsR = motor.getSlotsDoParticipante(roland);

        // Se o Danton estiver em Stagger, slotsD vem vazio; por isso checamos isEmpty() antes de pegar os dados, o mesmo pro Roland.
        if (slotsD.isEmpty()) {
            slotDantonSelecionado = null;
        } else {
            slotDantonSelecionado = slotsD.get(0);
        }

        if (slotsR.isEmpty()) {
            slotAlvoSelecionado = null;
        } else {
            slotAlvoSelecionado = slotsR.get(0);
        }
        mostrarItems();
    }

    // Limpa todos os elementos dinâmicos do turno anterior e redesenha a interface atualizada:
    // textos de HP/Stagger/Emoção, cristais de Luz, Dados de Velocidade, indicadores de alvo e cartas da mão
    private void mostrarItems() {
        // Remove da tela todos os JLabels dinâmicos guardados na lista 'mostrarItems'
        // para não sobrepor dados e cartas antigas em cima dos novos
        for (int i = 0; i < mostrarItems.size(); i++) {
            lblFundo.remove(mostrarItems.get(i));
        }
        mostrarItems.clear();

        // Atualiza os textos fixos dos HUDs laterais com os valores atuais de Emoção, Vida e Postura
        lblDantonEmocao.setText(String.valueOf(danton.getNivelEmocaoAtual()));
        lblDantonHp.setText(danton.getHpAtual() + "/" + danton.getHpMax());
        lblDantonStagger.setText(danton.getPosturaAtual() + "/" + danton.getPosturaMax());
        lblRolandEmocao.setText(String.valueOf(roland.getNivelEmocaoAtual()));
        lblRolandHp.setText(roland.getHpAtual() + "/" + roland.getHpMax());
        lblRolandStagger.setText(roland.getPosturaAtual() + "/" + roland.getPosturaMax());


        // Desenha a Luz (Podemos chamar de cristais de Luz) do Danton lado a lado (275 + i * 30):
        // se o índice i for menor que luzAtual, desenha cristal aceso; senão, desenha cristal apagado
        for (int i = 0; i < danton.getLuzMax(); i++) {
            JLabel lblLuz;
            if (i < danton.getLuzAtual()) {
                lblLuz = new JLabel(iconLightAtiva);
            } else {
                lblLuz = new JLabel(iconLightApagada);
            }
            lblLuz.setBounds(275 + (i * 30), 275, 28, 32);
            mostrarItems.add(lblLuz);
            lblFundo.add(lblLuz);
            lblFundo.setComponentZOrder(lblLuz, 0);
            // Define a ordem de profundidade (Z-Order) como 0 (camada mais à frente do painel).
            // Funciona como as camadas do Pixelorama ou qualquer softwere de arte: garante que os ícones criados dinamicamente
            // no turno fiquem visíveis por cima dos sprites e das molduras dos HUDs.
        }

        // Desenha os cristais de Luz do Roland seguindo a mesma lógica anterior
        for (int i = 0; i < roland.getLuzMax(); i++) {
            JLabel lblLuz;
            if (i < roland.getLuzAtual()) {
                lblLuz = new JLabel(iconLightAtiva);
            } else {
                lblLuz = new JLabel(iconLightApagada);
            }
            lblLuz.setBounds(835 + (i * 30), 275, 28, 32);
            mostrarItems.add(lblLuz);
            lblFundo.add(lblLuz);
            lblFundo.setComponentZOrder(lblLuz, 0);
        }

        List<DadosVelocidade> slotsR = motor.getSlotsDoParticipante(roland); // Define os slots do Roland
        List<DadosVelocidade> slotsD = motor.getSlotsDoParticipante(danton); // Define os slots do Danton

        // Desenha os Dados de Velocidade do Danton acima da cabeça dele
        // HorizontalTextPosition / VerticalTextPosition CENTER coloca o número bem no meio do ícone do dado
        // Borda amarela destaca qual dado está selecionado no momento

        for (int i = 0; i < slotsD.size(); i++) {
            DadosVelocidade slot = slotsD.get(i);
            JLabel lblDado = new JLabel(String.valueOf(slot.getValorRolado()), iconSpeedDice, SwingConstants.CENTER);
            lblDado.setBounds(290 + (i * 65), 215, 48, 48);
            lblDado.setHorizontalTextPosition(SwingConstants.CENTER);
            lblDado.setVerticalTextPosition(SwingConstants.CENTER);
            lblDado.setForeground(Color.WHITE);
            if (slot == slotDantonSelecionado) {
                lblDado.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            }

            // Clique direito remove a carta equipada e devolve a Luz; clique esquerdo seleciona este dado
            lblDado.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        motor.removerPaginaDanton(slot);
                    } else {
                        slotDantonSelecionado = slot;
                    }
                    mostrarItems();
                }
            });
            
            mostrarItems.add(lblDado);
            lblFundo.add(lblDado);
            lblFundo.setComponentZOrder(lblDado, 0);

            // Se o dado já tem uma carta equipada, exibe em azul claro (CYAN) acima dele o número (1, 2 ou 3), usado para saber melhor qual dado de velocidade do Roland
            // o jogador está mirano
            if (slot.getPaginaEquipada() != null && slot.getSlotAlvo() != null) {
                int numAlvo = slotsR.indexOf(slot.getSlotAlvo()) + 1;
                JLabel lblAlvo = new JLabel(String.valueOf(numAlvo), SwingConstants.CENTER);
                lblAlvo.setBounds(290 + (i * 65), 192, 48, 20);
                lblAlvo.setForeground(Color.CYAN);
                mostrarItems.add(lblAlvo);
                lblFundo.add(lblAlvo);
                lblFundo.setComponentZOrder(lblAlvo, 0);
            }
        }


        // Desenha os Dados de Velocidade do Roland na cabeça dele:
        // Clique marca este dado como alvo do Danton (borda laranja)
        // Passar o mouse (mouseEntered) abre o preview da carta que o Roland equipou nele
        for (int i = 0; i < slotsR.size(); i++) {
            DadosVelocidade slot = slotsR.get(i);
            JLabel lblDado = new JLabel(String.valueOf(slot.getValorRolado()), iconSpeedDice, SwingConstants.CENTER);
            lblDado.setBounds(850 + (i * 65), 215, 48, 48);
            lblDado.setHorizontalTextPosition(SwingConstants.CENTER);
            lblDado.setVerticalTextPosition(SwingConstants.CENTER);
            lblDado.setForeground(Color.RED);
            
            if (slot == slotAlvoSelecionado) {
                lblDado.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            }

            lblDado.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    slotAlvoSelecionado = slot;
                    mostrarItems();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (slot.getPaginaEquipada() != null) {
                        mostrarPreview(slot.getPaginaEquipada());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    lblPreviewFundo.setVisible(false);
                }
            });
            mostrarItems.add(lblDado);
            lblFundo.add(lblDado);
            lblFundo.setComponentZOrder(lblDado, 0);


            // Exibe em vermelho acima do dado do Roland qual dado do Danton (1, 2 ou 3) ele vai atacar
            // (se o jogador redirecionar com um dado mais rápido, esse número muda na hora)
            if (slot.getPaginaEquipada() != null && slot.getSlotAlvo() != null) {
                int numAlvo = slotsD.indexOf(slot.getSlotAlvo()) + 1;
                JLabel lblAlvo = new JLabel(String.valueOf(numAlvo), SwingConstants.CENTER);
                lblAlvo.setBounds(850 + (i * 65), 192, 48, 20);
                lblAlvo.setForeground(Color.RED);
                mostrarItems.add(lblAlvo);
                lblFundo.add(lblAlvo);
                lblFundo.setComponentZOrder(lblAlvo, 0);
            }
        }


        // Desenha as cartas da mão atual do Danton lado a lado na parte inferior da tela (y = 525)

        // Passar o mouse mostra os dados e a descrição da carta no painel de preview
        // Clicar equipa a carta no dado selecionado mirando no dado alvo escolhido
        List<PaginasCombate> mao = motor.getBaralhoJogador().getMao();
        for (int i = 0; i < mao.size(); i++) {
            PaginasCombate pag = mao.get(i);
            ImageIcon CartaEmSi = new ImageIcon(getClass().getResource("/Imagens/PagePreView.png"));
            Image CartaImg = CartaEmSi.getImage().getScaledInstance(130, 180, Image.SCALE_FAST);

            JLabel lblCarta = new JLabel(pag.getNome() + " (" + pag.getCustoLuz() + ")", new ImageIcon(CartaImg),
                    SwingConstants.CENTER);
            lblCarta.setBounds(330 + (i * 150), 525, 130, 180);
            lblCarta.setHorizontalTextPosition(SwingConstants.CENTER);
            lblCarta.setVerticalTextPosition(SwingConstants.CENTER);
            lblCarta.setForeground(Color.WHITE);
            lblCarta.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mostrarPreview(pag);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    lblPreviewFundo.setVisible(false);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (motor.equiparPaginaDanton(slotDantonSelecionado, pag, slotAlvoSelecionado)) {
                        lblPreviewFundo.setVisible(false);
                        mostrarItems();
                    }
                }
            });
            mostrarItems.add(lblCarta);
            lblFundo.add(lblCarta);
            lblFundo.setComponentZOrder(lblCarta, 0);
        }
        // Atualiza o layout e força o Swing a redesenhar todos os componentes novos na tela
        lblFundo.revalidate();
        lblFundo.repaint();
    }


    // Abre a caixa de preview da carta no canto esquerdo.
    // O JLabel do Swing aceita tags HTML básicas (<br>, <font color='...'>), o que permite
    // quebrar linhas e pintar dados ofensivos de vermelho e dados defensivos de azul num único JLabel.
    private void mostrarPreview(PaginasCombate pag) {
        ImageIcon CartaEmSi = new ImageIcon(getClass().getResource("/Imagens/PagePreView.png"));
        Image CartaImg = CartaEmSi.getImage().getScaledInstance(115, 176, Image.SCALE_FAST);
        lblPreviewCartaImg.setIcon(new ImageIcon(CartaImg));

        String textoDados = "<html>" + pag.getNome() + " (Luz: " + pag.getCustoLuz() + ")<br>";
        for (int i = 0; i < pag.getDados().size(); i++) {
            DadoPagina d = pag.getDados().get(i);
            String cor;
            if (d.getTipoDano() == TipoDano.CORTE || d.getTipoDano() == TipoDano.PERFURACAO
                    || d.getTipoDano() == TipoDano.CONTUSAO) {
                cor = "red";
            } else {
                cor = "blue";
            }
            textoDados += "<font color='" + cor + "'>" + d.getTipoDano() + ": " + d.getValorMin() + "-"
                    + d.getValorMax() + "</font><br>";
        }
        textoDados += "</html>";
        lblPreviewDados.setText(textoDados);
        lblPreviewTexto.setText("<html>" + pag.getDescricao() + "</html>");
        lblPreviewFundo.setVisible(true);
        lblFundo.setComponentZOrder(lblPreviewFundo, 0);
    }

    // Dispara a resolução do turno no MotorCombate e usa um Timer de 750ms para animar
    // cada Clash/ataque gravado na lista HistoricoCombate um por um na tela
    private void executarCena(CaixaDialogo caixaDialogo, JLabel lblIniciarCena, JLabel lblDadoClashDanton,
            JLabel lblDadoClashRoland) {
        atualizarMusica();  // Verifica se os níveis de emoção já chegaram a 3+ para trocar a música antes da ação
        lblIniciarCena.setVisible(false);  // Esconde o botão "Iniciar Cena" enquanto a animação está rodando
        motor.comecarCena(); // Executa toda a lógica matemática do turno de uma vez e preenche 'historico'
        List<HistoricoCombate> clashes = new ArrayList<>(motor.getHistorico());

        indiceClash = 0; // Começa do primeiro registro (índice 0) do histórico deste turno

        Timer timerClash = new Timer(750, null); // Cronômetro que dispara a cada 0,75 segundos para mostrar cada dado
        timerClash.addActionListener(e -> { 
            // A cada novo passo da animação, reseta ambos os personagens para a pose Idle (parado)
            // antes de ligar apenas o sprite correspondente ao golpe ou dano daquele Clash
            lblDantonIdle.setVisible(true);
            lblDantonBlock.setVisible(false);
            lblDantonEvade.setVisible(false);
            lblDantonSlash.setVisible(false);
            lblDantonPierce.setVisible(false);
            lblDantonDamaged.setVisible(false);
            lblDantonMoving.setVisible(false);

            lblRolandIdle.setVisible(true);
            lblRolandSlash.setVisible(false);
            lblRolandPierce.setVisible(false);
            lblRolandBlunt.setVisible(false);
            lblRolandMoving.setVisible(false);
            lblRolandBlocking.setVisible(false);
            lblRolandDamaged.setVisible(false);
            lblRolandEvade.setVisible(false);

            // Quando o contador 'indiceClash' chega ao fim da lista, todas as animações do turno terminaram
            if (indiceClash >= clashes.size()) {
                timerClash.stop(); // Para o cronômetro para não ficar rodando à toa
                lblDadoClashDanton.setVisible(false);
                lblDadoClashRoland.setVisible(false);
                mostrarItems(); // Atualiza a tela com os novos valores de HP, Postura e Luz
                lblIniciarCena.setVisible(true);

                // Verifica se o Danton ou o Roland zerou o HP neste turno
                if (motor.CombateEncerrado()) {
                    lblIniciarCena.setVisible(false);
                    String msg;
                    if (motor.dantonVenceu()) {
                        msg = "Roland recou. Recepção concluida.";
                    } else {
                        msg = "Derrota.";
                    }
                    // Exibe o diálogo final; ao fechar, para a música da luta e volta para a cena da rua
                    caixaDialogo.iniciar(List.of(new Dialogo(2, msg, null)), new Color(220, 45, 45), () -> {
                        paraMusica();
                        JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
                        janela.setContentPane(new BackStreetsForaApartamento(true));
                        janela.revalidate();
                        janela.repaint();

                    });
                    return;
                }

                // Se ninguém morreu, prepara o próximo turno
                iniciarCena();

                // Verifica se o Roland ativou a passiva "The_Black_Silence" e ainda não trocou os decks
                if (roland.jaAtivouPassiva("The_Black_Silence") && !trocouDeckFase2) {
                    trocouDeckFase2 = true; // Trava para nunca repetir a troca de deck nem o diálogo nos turnos seguinte
                    try {
                        // Substitui os dois baralhos por novos decks de 9 cartas exclusivos da Fase 2:
                        // Danton recebe o ID 7 ("Time for a Little Test") e Roland recebe o ID 10 ("Durandal")
                        List<PaginasCombate> todas = new PaginaCombateDAO().listarTodas();
                        Map<Integer, PaginasCombate> porId = new HashMap<>();
                        for (PaginasCombate p : todas) {
                            porId.put(p.getIdPagina(), p);
                        }

                        List<Integer> idsDantonFase2 = List.of(1, 5, 3, 4, 4, 5, 6, 6, 7);
                        List<Integer> idsRolandFase2 = List.of(1, 2, 3, 4, 4, 8, 8, 9, 10);

                        List<PaginasCombate> deckDantonF2 = new ArrayList<>();
                        for (int id : idsDantonFase2) {
                            deckDantonF2.add(porId.get(id));
                        }

                        List<PaginasCombate> deckRolandF2 = new ArrayList<>();
                        for (int id : idsRolandFase2) {
                            deckRolandF2.add(porId.get(id));
                        }  
                        
                        // Cria o novo baralho do Danton, puxa 4 cartas novas para a mão e entrega ao MotorCombate
                        Baralho novoBaralhoDanton = new Baralho(deckDantonF2);
                        novoBaralhoDanton.comprarMaoInicial();
                        motor.setBaralhoJogador(novoBaralhoDanton);

                        // Cria o novo baralho do Roland com Durandal e puxa 4 cartas novas
                        Baralho novoBaralhoRoland = new Baralho(deckRolandF2);
                        novoBaralhoRoland.comprarMaoInicial();
                        baralhosInimigos.put(roland, novoBaralhoRoland);
                    } catch (Exception ex) {
                        System.out.println("Erro ao trocar decks da Fase 2: " + ex.getMessage());
                    }

                    // Dispara a fala de transição da Fase 2 do Roland e troca a trilha sonora para RolandFight.wav
                    Npc npcRoland = new Npc(3, "Roland", null);
                    caixaDialogo.iniciar(
                            List.of(new Dialogo(3, "Vejo que tenho que ser mais serio.", npcRoland)),
                            new Color(220, 45, 45),
                            () -> mostrarItems());
                            atualizarMusica(); //Atualiza a musica na hora que começa o dialogo
                }
                return;
            }


            // Pega o Clash atual da lista e avança o cursor para o próximo tick do Timer
            HistoricoCombate h = clashes.get(indiceClash);
            indiceClash++;


            // Como o atacante no registro pode ser o Danton ou o Roland, identificamos quem atacou
            // para colocar o valor rolado de cada um na caixa certa da tela (esquerda = Danton, direita = Roland)
            boolean dantonAtacando = (h.getAtacante() == danton);
            int valDanton;
            int valRoland;
            if (dantonAtacando) {
                valDanton = h.getValorRoladoAtacante();
                valRoland = h.getValorRoladoDefensor();
            } else {
                valDanton = h.getValorRoladoDefensor();
                valRoland = h.getValorRoladoAtacante();
            }

            // Troca a cor do dado, vermelho (ofensivo) e azul (bloqueio/esquiva) conforme o tipo do dado
            if (h.getTipoDano() == TipoDano.BLOQUEIO || h.getTipoDano() == TipoDano.ESQUIVA) {
                if (dantonAtacando) {
                    lblDadoClashDanton.setIcon(iconDefensiveDice);
                    lblDadoClashRoland.setIcon(iconOfensiveDice);
                } else {
                    lblDadoClashDanton.setIcon(iconOfensiveDice);
                    lblDadoClashRoland.setIcon(iconDefensiveDice);
                }
            } else {
                lblDadoClashDanton.setIcon(iconOfensiveDice);
                lblDadoClashRoland.setIcon(iconOfensiveDice);
            }

            // Atualiza os números nos dados centrais; se val == 0 (ataque unilateral), esconde o dado do defensor
            lblDadoClashDanton.setText(String.valueOf(valDanton));
            lblDadoClashRoland.setText(String.valueOf(valRoland));
            lblDadoClashDanton.setVisible(valDanton > 0);
            lblDadoClashRoland.setVisible(valRoland > 0);
            lblFundo.setComponentZOrder(lblDadoClashDanton, 0);
            lblFundo.setComponentZOrder(lblDadoClashRoland, 0);


            // Colore as bordas dos dados (Verde = venceu, Vermelho = perdeu, Amarelo = empate)
            // e ativa o sprite de ataque/defesa do vencedor e o sprite de dano (Hit/Hurt) do perdedor
            if (valDanton > valRoland) {
                lblDadoClashDanton.setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
                lblDadoClashRoland.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
                lblDantonIdle.setVisible(false);
                if (h.getTipoDano() == TipoDano.PERFURACAO) {
                    lblDantonPierce.setVisible(true);
                } else if (h.getTipoDano() == TipoDano.BLOQUEIO) {
                    lblDantonBlock.setVisible(true);
                } else if (h.getTipoDano() == TipoDano.ESQUIVA) {
                    lblDantonEvade.setVisible(true);
                } else {
                    lblDantonSlash.setVisible(true);
                }
                lblRolandIdle.setVisible(false);
                lblRolandDamaged.setVisible(true);
            } else if (valRoland > valDanton) {
                lblDadoClashDanton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
                lblDadoClashRoland.setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
                lblRolandIdle.setVisible(false);
                if (h.getTipoDano() == TipoDano.PERFURACAO) {
                    lblRolandPierce.setVisible(true);
                } else if (h.getTipoDano() == TipoDano.CONTUSAO) {
                    lblRolandBlunt.setVisible(true);
                } else if (h.getTipoDano() == TipoDano.BLOQUEIO) {
                    lblRolandBlocking.setVisible(true);
                } else if (h.getTipoDano() == TipoDano.ESQUIVA) {
                    lblRolandEvade.setVisible(true);
                } else {
                    lblRolandSlash.setVisible(true);
                }
                lblDantonIdle.setVisible(false);
                lblDantonDamaged.setVisible(true);
            } else {
                lblDadoClashDanton.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
                lblDadoClashRoland.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            }
    
        });
        timerClash.setInitialDelay(0); // Faz o Clash aparecer na hora em que o jogador clica, sem esperar 750ms
        timerClash.start();
    }


    // Para a música anterior (se houver) e abre o novo arquivo .wav em loop contínuo usando Clip
    private void tocarMusica(String caminho) {
        try {
            if (musicaLuta != null) {
                musicaLuta.stop();
                musicaLuta.close();
            }
            AudioInputStream audio = AudioSystem.getAudioInputStream(getClass().getResource(caminho));
            musicaLuta = AudioSystem.getClip();
            musicaLuta.open(audio);
            musicaLuta.loop(Clip.LOOP_CONTINUOUSLY);
            musicaLuta.start();
        } catch (Exception e) {
            System.out.println("Erro ao tocar música da luta: " + e.getMessage());
        }
    }


    // Gerencia as 3 músicas da luta conforme o clima da batalha avança.
    // A variável 'musicaAtual' evita reiniciar uma faixa que já está tocando

    // 1 = Keter.wav (início) -> 2 = RatFight.wav (ambos com Emoção >= 3) -> 3 = RolandFight.wav (Fase 2)
    private void atualizarMusica() {
        if (roland != null && roland.jaAtivouPassiva("The_Black_Silence")) {
            if (musicaAtual != 3) {
                musicaAtual = 3;
                tocarMusica("/Musicas/RolandFight.wav");
            }
        } else if (danton != null && roland != null
                && danton.getNivelEmocaoAtual() >= 3
                && roland.getNivelEmocaoAtual() >= 3) {
            if (musicaAtual != 2) {
                musicaAtual = 2;
                tocarMusica("/Musicas/RatFight.wav");
            }
        } else {
            if (musicaAtual != 1) {
                musicaAtual = 1;
                tocarMusica("/Musicas/Keter.wav");
            }
        }
    }

    // Encerra a música e libera o recurso de áudio ao sair da tela de combate
    private void paraMusica() {
        if (musicaLuta != null) {
            musicaLuta.stop();
            musicaLuta.close();
            musicaLuta = null;
        }
        musicaAtual = 0;
    }
}