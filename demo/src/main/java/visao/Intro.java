package visao;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import modelo.Dialogo;
import modelo.Npc;
//Comentarios feitos por Davi Casagrande

// Essa classe cuida da intro do jogo, onde a Carmen apresenta o começo da história.
// essa classe também controla as falas, os textos aparecendo aos poucos e os audios.
public class Intro extends JPanel {

    private int falaAtual = 0; // Guarda o indice da frase que vai ser usado no vetor de string
    private int letraAtual = 0; // Conta quantas letras foram na frase atual
    private Timer timerTexto; // O timer que é usado para colocar a velocidade do texto
    private Clip musicaIntro; // controla a musica
    private Clip vozCarmen; // controla o audio das dublagens da Carmen
    private boolean terminou = false; // ve se o dialogo terminou

    private Npc carmen = new Npc(1, "???", null); // cria o NPC da carmen
//falas da intro
    private List<Dialogo> falasCarmen = List.of(
            new Dialogo(1, "Diga-me, o que torna uma pessoa importante?", carmen),
            new Dialogo(2,"Será a força que ela possui? Um motivo para proteger alguém? Os sacrifícios feitos ao longo do caminho?",carmen),
            new Dialogo(3,"Nesta cidade, as pessoas recebem um valor antes mesmo de terem a chance de provar o seu próprio mérito",carmen),
            new Dialogo(4,"Alguns nascem em uma vida de privilégios; outros passam a vida inteira apenas tentando ver o dia de amanhã.",carmen),
            new Dialogo(5,"E, ainda assim, mesmo aqueles que parecem não ter importância alguma carregam algo consigo.",carmen),
            new Dialogo(6, "Um desejo, um arrependimento ou até mesmo um sonho do qual não conseguem abrir mão.",carmen),
            new Dialogo(7, "Agora, o que você fará de si mesmo?", carmen),
            new Dialogo(8, "Conceda a sua importância a esta cidade.", carmen));

    public Intro() {
        setLayout(null);
        setBackground(Color.BLACK);
        tocarMusica("/Musicas/The Reverberation Ensemble Lobby.wav");

        // a placa aonde fica o nome
        ImageIcon rawPlaca = new ImageIcon(getClass().getResource("/Imagens/CaixaNome.png"));
        Image imgPlaca = rawPlaca.getImage().getScaledInstance(240, 104, Image.SCALE_FAST);
        JLabel lblPlaca = new JLabel(new ImageIcon(imgPlaca));
        lblPlaca.setBounds(55, 425, 240, 104);
        lblPlaca.setLayout(null);

        // Aonde coloca o nome na placa, e o SwingConstants.Center centraliza o nome no
        // meio
        JLabel lblNome = new JLabel("???", SwingConstants.CENTER);
        lblNome.setBounds(85, 42, 145, 42);
        lblNome.setForeground(new Color(235, 220, 190));
        lblPlaca.add(lblNome);

        // O lugar onde o dialogo fica em si, o html obriga cortar o texto em partes
        // caso passe da caixa do dialogo
        ImageIcon rawCaixa = new ImageIcon(getClass().getResource("/Imagens/CaixaParteDialogo.png"));
        Image imgCaixa = rawCaixa.getImage().getScaledInstance(1160, 180, Image.SCALE_FAST);
        JLabel lblCaixa = new JLabel(new ImageIcon(imgCaixa));
        lblCaixa.setBounds(80, 500, 1160, 180);
        lblCaixa.setLayout(null);

        JLabel lblTexto = new JLabel("");
        lblTexto.setBounds(45, 32, 1070, 120);
        lblTexto.setForeground(new Color(220, 45, 45));
        lblTexto.setVerticalAlignment(SwingConstants.TOP);
        lblCaixa.add(lblTexto);

        // Carrega as fontes customizadas Noto Sans Display SemiCondensed
        try {
            Font fonteNome = Font.createFont(
                    Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/Fontes/NotoSansDisplay_SemiCondensed-ExtraBold.ttf"))
                    .deriveFont(22f);
            lblNome.setFont(fonteNome);

            Font fonteTexto = Font.createFont(
                    Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/Fontes/NotoSansDisplay_SemiCondensed-Regular.ttf"))
                    .deriveFont(24f);
            lblTexto.setFont(fonteTexto);
        } catch (Exception e) {
            // Caso não encontre o arquivo .ttf, usa SansSerif para o jogo não travar
            lblNome.setFont(new Font("SansSerif", Font.BOLD, 22));
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 24));
            System.out.println("Aviso: Fonte .ttf não encontrada, usando fonte padrão.");
        }

        add(lblPlaca);
        add(lblCaixa);

// Começa a primeira dublagem junto com a primeira fala escrita.
        tocarDublagem(1);

        //  Timer que escreve 1 letra a cada 30 milissegundos
        timerTexto = new Timer(30, e -> {
            String fraseCompleta = falasCarmen.get(falaAtual).getTexto();
            if (letraAtual < fraseCompleta.length()) {
                letraAtual++;
                lblTexto.setText("<html>" + fraseCompleta.substring(0, letraAtual) + "</html>");
            } else {
                timerTexto.stop();
            }
        });
        timerTexto.start(); // começa o timer para escrever

        // Esse listener detecta quando o jogador clica no painel.
        // O clique serve tanto para terminar de revelar a frase quanto para avançar.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Se a introdução já acabou, ignora qualquer outro clique.
                if (terminou)
                    return;

                String fraseCompleta = falasCarmen.get(falaAtual).getTexto();

                // Se ainda não terminou de escrever a frase atual, completa tudo na hora
                if (letraAtual < fraseCompleta.length()) {
                    timerTexto.stop();
                    letraAtual = fraseCompleta.length();
                    lblTexto.setText("<html>" + fraseCompleta + "</html>");
                    return;
                }

                // Se já terminou de escrever, passa para a próxima fala
                falaAtual++;
                if (falaAtual < falasCarmen.size()) {
                    letraAtual = 0;
                    lblTexto.setText("");
                    tocarDublagem(falaAtual + 1);
                    timerTexto.start();
                } else {
                    lblPlaca.setVisible(false);
                    lblCaixa.setVisible(false);
                    setBackground(Color.WHITE);
                    pararDublagem();
                    pararMusica();
                    terminou = true;
                    JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(Intro.this);
                    janela.setContentPane(new ApartamentoDanton());
                    janela.revalidate();
                    janela.repaint();
                }
            }
        });
    }

    private void pararMusica() {
        if (musicaIntro != null) {
            musicaIntro.stop();
            musicaIntro.close();
        }
    }

    private void tocarDublagem(int numeroFrase) {
        pararDublagem();
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                    getClass().getResource("/Dublagems/CarmenFrase" + numeroFrase + ".wav"));
            vozCarmen = AudioSystem.getClip();
            vozCarmen.open(audio);
            vozCarmen.start();
        } catch (Exception e) {
            // Mostra uma mensagem caso o arquivo não exista ou não possa ser tocado.
            System.out.println("Erro ao tocar dublagem " + numeroFrase + ": " + e.getMessage());
        }
    }

    private void pararDublagem() {
        if (vozCarmen != null) {
            vozCarmen.stop();
            vozCarmen.close();
        }
    }
// Inicia a música de fundo em loop, informando se der erro.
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