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

    private MotorCombate motor;
    private ParticipanteCombate danton;
    private ParticipanteCombate roland;
    private Map<ParticipanteCombate, Baralho> baralhosInimigos = new HashMap<>();
    private DadosVelocidade slotDantonSelecionado;
    private DadosVelocidade slotAlvoSelecionado;
    private List<JLabel> mostrarItems = new ArrayList<>();
    private ImageIcon iconSpeedDice;
    private ImageIcon iconOfensiveDice;
    private ImageIcon iconDefensiveDice;
    private ImageIcon iconLightAtiva;
    private ImageIcon iconLightApagada;
    private JLabel lblFundo;
    private JLabel lblDantonIdle, lblDantonBlock, lblDantonEvade, lblDantonSlash, lblDantonPierce, lblDantonDamaged,
            lblDantonMoving;
    private JLabel lblRolandIdle, lblRolandSlash, lblRolandPierce, lblRolandBlunt, lblRolandMoving, lblRolandBlocking,
            lblRolandDamaged, lblRolandEvade;
    private JLabel lblDantonEmocao, lblDantonHp, lblDantonStagger, lblRolandEmocao, lblRolandHp, lblRolandStagger;
    private JLabel lblPreviewFundo, lblPreviewCartaImg, lblPreviewDados, lblPreviewTexto;
    private int indiceClash = 0;
    private Clip musicaLuta;
    private int musicaAtual = 0;
    private boolean trocouDeckFase2 = false;

    public TesteComabateRoland() {
        setLayout(null);
        setBackground(Color.BLACK);

        CaixaDialogo caixaDialogo = new CaixaDialogo(this);

        // background da luta
        ImageIcon backgroundLutaEmSi = new ImageIcon(getClass().getResource("/Imagens/rolandbattle.png"));
        Image fundoImg = backgroundLutaEmSi.getImage().getScaledInstance(1280, 720, Image.SCALE_FAST);
        lblFundo = new JLabel(new ImageIcon(fundoImg));
        lblFundo.setBounds(0, 0, 1280, 720);
        lblFundo.setLayout(null);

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

        // SpeedDices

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

        lblDantonEmocao = new JLabel("0");
        lblDantonEmocao.setBounds(150, 162, 46, 46);
        lblDantonEmocao.setForeground(Color.BLACK);
        lblDantonEmocao.setFont(new Font("Serif", Font.BOLD, 40));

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
        atualizarMusica();

        Npc Carmen = new Npc(1, "???", null);
        List<Dialogo> falaInicial = List.of(
                new Dialogo(1, "Boa sorte.", Carmen));

        caixaDialogo.iniciar(falaInicial, new Color(220, 45, 45), () -> {
            carregarCombate();
            iniciarCena();
        });
    }

    private void carregarCombate() {
        try {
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

            dBanco.getResistencias().setHp(TipoDano.CORTE, 0.8f);
            dBanco.getResistencias().setStagger(TipoDano.CORTE, 0.8f);
            dBanco.getResistencias().setHp(TipoDano.PERFURACAO, 1.2f);
            dBanco.getResistencias().setStagger(TipoDano.PERFURACAO, 1.2f);
            dBanco.getResistencias().setHp(TipoDano.CONTUSAO, 1.0f);
            dBanco.getResistencias().setStagger(TipoDano.CONTUSAO, 1.0f);

            danton = ParticipanteCombate.deDanton(1, combate, dBanco);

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

            List<PaginasCombate> todas = new PaginaCombateDAO().listarTodas();
            Map<Integer, PaginasCombate> porId = new HashMap<>();
            for (int i = 0; i < todas.size(); i++) {
                PaginasCombate p = todas.get(i);
                porId.put(p.getIdPagina(), p);
            }

            List<PaginasCombate> deckDanton = new ArrayList<>();
            List<Integer> idsDanton = List.of(1, 1, 2, 2, 3, 4, 5, 6, 6);
            for (int i = 0; i < idsDanton.size(); i++) {
                int id = idsDanton.get(i);
                if (porId.containsKey(id)) {
                    deckDanton.add(porId.get(id));
                }
            }

            List<PaginasCombate> deckRoland = new ArrayList<>();
            List<Integer> idsRoland = List.of(1, 1, 2, 2, 3, 3, 4, 8, 9);
            for (int i = 0; i < idsRoland.size(); i++) {
                int id = idsRoland.get(i);
                if (porId.containsKey(id)) {
                    deckRoland.add(porId.get(id));
                }
            }

            baralhosInimigos.put(roland, new Baralho(deckRoland));
            motor = new MotorCombate(combate, new Baralho(deckDanton), List.of(roland), danton);
        } catch (Exception e) {
            System.out.println("Erro ao carregar combate: " + e.getMessage());
        }
    }

    private void iniciarCena() {
        motor.iniciaCena();
        motor.prepararAcoesInimigos(baralhosInimigos);

        List<DadosVelocidade> slotsD = motor.getSlotsDoParticipante(danton);
        List<DadosVelocidade> slotsR = motor.getSlotsDoParticipante(roland);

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

    private void mostrarItems() {
        for (int i = 0; i < mostrarItems.size(); i++) {
            lblFundo.remove(mostrarItems.get(i));
        }
        mostrarItems.clear();

        lblDantonEmocao.setText(String.valueOf(danton.getNivelEmocaoAtual()));
        lblDantonHp.setText(danton.getHpAtual() + "/" + danton.getHpMax());
        lblDantonStagger.setText(danton.getPosturaAtual() + "/" + danton.getPosturaMax());
        lblRolandEmocao.setText(String.valueOf(roland.getNivelEmocaoAtual()));
        lblRolandHp.setText(roland.getHpAtual() + "/" + roland.getHpMax());
        lblRolandStagger.setText(roland.getPosturaAtual() + "/" + roland.getPosturaMax());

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
        }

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

        List<DadosVelocidade> slotsR = motor.getSlotsDoParticipante(roland);
        List<DadosVelocidade> slotsD = motor.getSlotsDoParticipante(danton);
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

        lblFundo.revalidate();
        lblFundo.repaint();
    }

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

    private void executarCena(CaixaDialogo caixaDialogo, JLabel lblIniciarCena, JLabel lblDadoClashDanton,
            JLabel lblDadoClashRoland) {
        atualizarMusica();
        lblIniciarCena.setVisible(false);
        motor.comecarCena();
        List<HistoricoCombate> clashes = new ArrayList<>(motor.getHistorico());

        indiceClash = 0;
        Timer timerClash = new Timer(750, null);
        timerClash.addActionListener(e -> {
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

            if (indiceClash >= clashes.size()) {
                timerClash.stop();
                lblDadoClashDanton.setVisible(false);
                lblDadoClashRoland.setVisible(false);
                mostrarItems();
                lblIniciarCena.setVisible(true);

                if (motor.CombateEncerrado()) {
                    lblIniciarCena.setVisible(false);
                    String msg;
                    if (motor.dantonVenceu()) {
                        msg = "Roland recou. Recepção concluida.";
                    } else {
                        msg = "Derrota.";
                    }
                    caixaDialogo.iniciar(List.of(new Dialogo(2, msg, null)), new Color(220, 45, 45), () -> {
                        paraMusica();
                        JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
                        janela.setContentPane(new BackStreetsForaApartamento(true));
                        janela.revalidate();
                        janela.repaint();

                    });
                    return;
                }

                iniciarCena();
                if (roland.jaAtivouPassiva("The_Black_Silence") && !trocouDeckFase2) {
                    trocouDeckFase2 = true;
                    try {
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

                        Baralho novoBaralhoDanton = new Baralho(deckDantonF2);
                        novoBaralhoDanton.comprarMaoInicial();
                        motor.setBaralhoJogador(novoBaralhoDanton);

                        Baralho novoBaralhoRoland = new Baralho(deckRolandF2);
                        novoBaralhoRoland.comprarMaoInicial();
                        baralhosInimigos.put(roland, novoBaralhoRoland);
                    } catch (Exception ex) {
                        System.out.println("Erro ao trocar decks da Fase 2: " + ex.getMessage());
                    }

                    Npc npcRoland = new Npc(3, "Roland", null);
                    caixaDialogo.iniciar(
                            List.of(new Dialogo(3, "Vejo que tenho que ser mais serio.", npcRoland)),
                            new Color(220, 45, 45),
                            () -> mostrarItems());
                            atualizarMusica();
                }
                return;
            }

            HistoricoCombate h = clashes.get(indiceClash);
            indiceClash++;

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

            lblDadoClashDanton.setText(String.valueOf(valDanton));
            lblDadoClashRoland.setText(String.valueOf(valRoland));
            lblDadoClashDanton.setVisible(valDanton > 0);
            lblDadoClashRoland.setVisible(valRoland > 0);
            lblFundo.setComponentZOrder(lblDadoClashDanton, 0);
            lblFundo.setComponentZOrder(lblDadoClashRoland, 0);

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

            if (roland.jaAtivouPassiva("The_Black_Silence")) {
                try {
                    List<PaginasCombate> todas = new PaginaCombateDAO().listarTodas();
                    for (int i = 0; i < todas.size(); i++) {
                        PaginasCombate p = todas.get(i);
                        if (p.getIdPagina() == 7) {
                            motor.getBaralhoJogador().getMao().add(p);
                        }
                        if (p.getIdPagina() == 10) {
                            baralhosInimigos.get(roland).getMao().add(p);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println("Erro ao adicionar cartas da Fase 2: " + ex.getMessage());
                }
            }
        });
        timerClash.setInitialDelay(0);
        timerClash.start();
    }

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

    private void paraMusica() {
        if (musicaLuta != null) {
            musicaLuta.stop();
            musicaLuta.close();
            musicaLuta = null;
        }
        musicaAtual = 0;
    }
}