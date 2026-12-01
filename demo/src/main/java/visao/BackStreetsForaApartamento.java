package visao;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

import controle.ControleSave;
import modelo.Area;
import modelo.Dialogo;
import modelo.Npc;
import modelo.Objeto;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BackStreetsForaApartamento extends JPanel {

    private static final boolean DEBUG = true;

    private MovimentacaoDanton danton;
    private Timer gameLoop;
    private boolean trocandoCena = false;
    private Clip musicaIntro;
    private final ControleSave ControleSave = new ControleSave();

    public BackStreetsForaApartamento() {
        this(false);
    }

    public static boolean jaViuIntroRua = false;

    public BackStreetsForaApartamento(boolean carregandoSave) {
        setLayout(null);
        setBackground(Color.BLACK);
        CaixaDialogo caixaDialogo = new CaixaDialogo(this);

        ImageIcon fundoIcon = new ImageIcon(getClass().getResource("/Imagens/fronthome.png"));

        int largura = 1280;
        int altura = largura * fundoIcon.getIconHeight() / fundoIcon.getIconWidth(); // mantém a proporção

        Image fundoImg = fundoIcon.getImage().getScaledInstance(largura, altura, Image.SCALE_FAST);
        JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
        lblFundo.setBounds(0, (720 - altura) / 2, largura, altura); // centraliza na tela de 720
        lblFundo.setLayout(null);

        ImageIcon TesteEmSi = new ImageIcon(getClass().getResource("/Imagens/Fogao.png"));
        Image ApartTeste = TesteEmSi.getImage().getScaledInstance(72, 72, Image.SCALE_FAST);
        JLabel lblTeste = new JLabel(new ImageIcon(ApartTeste));
        lblTeste.setBounds(820, 460, 72, 72);

        Area areaBackStreets = new Area();
        areaBackStreets.setIdArea(2);

        List<Rectangle> pisos = List.of(
                new Rectangle(0, 450, 1260, 180),
                new Rectangle(330, 400, 540, 50));

        List<Objeto> objetos = new java.util.ArrayList<>();
        objetos.add(new Objeto(16, "Fogão", true, areaBackStreets));

        Map<Integer, Rectangle> hitboxes = new HashMap<>();
        Rectangle b = lblTeste.getBounds();
        hitboxes.put(16, new Rectangle(b.x - 15, b.y + b.height - 60, b.width + 30, 60));

        Rectangle Exit = new Rectangle(0, 450, 60, 180);
        Rectangle zonaPorta = new Rectangle(990, 450, 140, 130);

        danton = new MovimentacaoDanton(this, 1040, 420, 150, 4, pisos, () -> {
            if (Exit.contains(danton.getPes())) {
                RolandFight();
            }
        });

        danton.setObjetos(objetos, hitboxes);

        danton.setAoInteragir(() -> {
            if (zonaPorta.contains(danton.getPes())) {
                entrarNoApartamento();
            }

            Objeto objeto = danton.getObjetoInterativoProximo();
            if (objeto != null && objeto.getIdObjeto() == 16) {
                danton.setTravado(true);
                caixaDialogo.iniciar(
                        List.of(new Dialogo(18, "Progresso salvo.", null)),
                        new Color(235, 220, 190),
                        () -> {
                            ControleSave.salvar(areaBackStreets.getIdArea(), danton.getX(), danton.getY());
                            danton.setTravado(false);
                        });
            }
        });

        if (DEBUG) {
            for (Rectangle piso : pisos) {
                caixaDebug(lblFundo, piso, Color.GREEN);
            }
            caixaDebug(lblFundo, Exit, Color.MAGENTA);
            caixaDebug(lblFundo, zonaPorta, Color.CYAN);
            caixaDebug(lblFundo, hitboxes.get(16), Color.BLUE);
            Rectangle zonaSave = new Rectangle(hitboxes.get(16));
            zonaSave.grow(15, 15);
            caixaDebug(lblFundo, zonaSave, Color.YELLOW);
        }

        lblFundo.add(danton.getSprite());
        lblFundo.add(lblTeste);
        add(lblFundo);

        gameLoop = new Timer(16, e -> danton.atualizar());
        gameLoop.start();

        if (!carregandoSave && !jaViuIntroRua) {
            jaViuIntroRua = true;
            Npc npcDanton = new modelo.Npc(2, "Danton", null);

            List<Dialogo> primeirasFalas = List.of(
                    new Dialogo(15, "As Backstreets.", npcDanton),
                    new Dialogo(16, "Eu não tenho mais nada para reclamar sobre esse lugar.", npcDanton),
                    new Dialogo(17, "Espero que dessa vez seja diferente.", npcDanton));

            List<String> AudiosPrimeriasFalas = List.of(
                    "/Dublagems/AudioDanton1.wav",
                    "/Dublagems/AudioDanton2.wav",
                    "/Dublagems/AudioDanton3.wav");

            danton.setTravado(true);
            caixaDialogo.iniciar(primeirasFalas, AudiosPrimeriasFalas, new Color(235, 220, 190), () -> {
                danton.setTravado(false);
                tocarMusica("/Musicas/ch1_BackStreet.wav");
            });
        } else {
            jaViuIntroRua = true;
            tocarMusica("/Musicas/ch1_BackStreet.wav");
        }
    }

    private void caixaDebug(JLabel fundo, Rectangle area, Color cor) {
        JLabel caixa = new JLabel();
        caixa.setBounds(area);
        caixa.setBorder(BorderFactory.createLineBorder(cor, 1));
        fundo.add(caixa);
    }

    private void entrarNoApartamento() {
        if (trocandoCena)
            return;
        trocandoCena = true;
        danton.setTravado(true);

        if (musicaIntro != null) {
            musicaIntro.stop();
            musicaIntro.close();
        }

        JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
        janela.setContentPane(new ApartamentoDanton(true));
        janela.revalidate();
        janela.repaint();
    }

    private void RolandFight() {
        if (trocandoCena)
            return;
        trocandoCena = true;
        danton.setTravado(true);

        if (musicaIntro != null) {
            musicaIntro.stop();
            musicaIntro.close();
        }

        JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
        janela.setContentPane(new TesteComabateRoland());
        janela.revalidate();
        janela.repaint();
    }

    public void carregarPosicaoSave(int x, int y) {
        danton.setPosicao(x, y);
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        gameLoop.stop();
        danton.parar();
        if (musicaIntro != null) {
            musicaIntro.stop();
            musicaIntro.close();
        }
    }

    private void tocarMusica(String caminho) {
        try {
            AudioInputStream audio = AudioSystem
                    .getAudioInputStream(getClass().getResource(caminho));
            musicaIntro = AudioSystem.getClip();
            musicaIntro.open(audio);
            musicaIntro.loop(Clip.LOOP_CONTINUOUSLY);
            musicaIntro.start();
        } catch (Exception e) {
            System.out.println("Erro ao tocar música do menu: " + e.getMessage());
        }
    }
}