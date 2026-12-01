package visao;

import javax.swing.*;

import dao.SaveGameDAO;
import modelo.SaveGame;

import javax.sound.sampled.*;

public class TheMenu extends JPanel {

    private double tempo = 0;
    private Clip musicaMenu;
    private Timer animacaoTitle;

    public TheMenu() {

        tocarMusica("/Musicas/Result Theme.wav");
        setLayout(null);

        // fundo do jogo
        ImageIcon fundoTheCity = new ImageIcon(getClass().getResource("/Imagens/MENUTHECITY.png"));
        JLabel lblFundo = new JLabel(fundoTheCity);
        lblFundo.setBounds(0, 0, 1280, 720);
        lblFundo.setLayout(null);

        // as cortinas
        ImageIcon iconCortinaEsq = new ImageIcon(getClass().getResource("/Imagens/CortinaEsquerda.png"));
        JLabel lblCortinaEsq = new JLabel(iconCortinaEsq);
        lblCortinaEsq.setBounds(210, 0, 1280, 720);

        ImageIcon iconCortinaDir = new ImageIcon(getClass().getResource("/Imagens/CortinaDireita.png"));
        JLabel lblCortinaDir = new JLabel(iconCortinaDir);
        lblCortinaDir.setBounds(-210, 0, 1280, 720);

        lblFundo.add(lblCortinaEsq);
        lblFundo.add(lblCortinaDir);

        // o botao de play
        ImageIcon PlayTheCity = new ImageIcon(getClass().getResource("/Imagens/PLAYCERTO.png"));
        JButton btnPlay = new JButton(PlayTheCity);

        int playX = (1280 - PlayTheCity.getIconWidth()) / 2;
        int playY = 470;

        btnPlay.setBounds(playX, playY, PlayTheCity.getIconWidth(), PlayTheCity.getIconHeight());
        btnPlay.setBorderPainted(false);
        btnPlay.setContentAreaFilled(false);
        btnPlay.setFocusPainted(false);

        // backGround da seleção
        ImageIcon iconSelecao = new ImageIcon(getClass().getResource("/Imagens/BackGroundSelecao.png"));
        JLabel lblSelecao = new JLabel(iconSelecao);
        lblSelecao.setBounds(0, 0, 1280, 720);
        lblSelecao.setLayout(null);
        lblSelecao.setVisible(false);

        JButton btnContinue = new JButton(new ImageIcon(getClass().getResource("/Imagens/Continue.png")));
        btnContinue.setBounds(290, 405, 260, 105);
        btnContinue.setBorderPainted(false);
        btnContinue.setContentAreaFilled(false);
        btnContinue.setFocusPainted(false);

        ImageIcon iconNewGame = new ImageIcon(getClass().getResource("/Imagens/NewGame.png"));
        JButton btnNewGame = new JButton(iconNewGame);
        btnNewGame.setBounds(680, 405, iconNewGame.getIconWidth(), iconNewGame.getIconHeight());
        btnNewGame.setBorderPainted(false);
        btnNewGame.setContentAreaFilled(false);
        btnNewGame.setFocusPainted(false);

        lblSelecao.add(btnContinue);
        lblSelecao.add(btnNewGame);

        btnNewGame.addActionListener(e -> {
            BackStreetsForaApartamento.jaViuIntroRua = false;
            pararMenu();
            JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
            janela.setContentPane(new Intro());
            janela.revalidate();
            janela.repaint();
        });

        btnContinue.addActionListener(e -> {
            try {
                SaveGame ultimoSave = new SaveGameDAO().buscarUltimo();
                if (ultimoSave == null) {
                    JOptionPane.showMessageDialog(this, "Nenhum save encontrado no banco de dados!");
                    return;
                }

                pararMenu();
                JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);

                if (ultimoSave.getIdAreaAtual() == 1) {
                    ApartamentoDanton apt = new ApartamentoDanton(true);
                    apt.carregarPosicaoSave(ultimoSave.getPosicaoX(), ultimoSave.getPosicaoY());
                    janela.setContentPane(apt);
                } else {
                    BackStreetsForaApartamento rua = new BackStreetsForaApartamento(true);
                    rua.carregarPosicaoSave(ultimoSave.getPosicaoX(), ultimoSave.getPosicaoY());
                    janela.setContentPane(rua);
                }
                janela.revalidate();
                janela.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar save: " + ex.getMessage());
            }
        });

        // conecta o botao para o evento diretamente em vez de fazer um actionlistener
        // gigantesco
        btnPlay.addActionListener(e -> {
            btnPlay.setVisible(false);
            lblSelecao.setVisible(true);
        });

        ImageIcon TheTitleCity = new ImageIcon(getClass().getResource("/Imagens/MENUTHECITYTITULO.png"));
        JLabel lblTitle = new JLabel(TheTitleCity);
        lblTitle.setBounds(0, 0, 1280, 720);

        lblFundo.add(lblSelecao);
        lblFundo.add(lblCortinaEsq);
        lblFundo.add(lblCortinaDir);
        lblFundo.add(btnPlay);
        lblFundo.add(lblTitle);
        add(lblFundo);

        Timer timerCortina = new Timer(16, null);
        timerCortina.addActionListener(e -> {
            int xEsq = lblCortinaEsq.getX();
            int xDir = lblCortinaDir.getX();

            if (xEsq > -210) {
                lblCortinaEsq.setLocation(xEsq - 6, 0);
                lblCortinaDir.setLocation(xDir + 6, 0);
            } else {
                lblCortinaEsq.setLocation(-210, 0);
                lblCortinaDir.setLocation(210, 0);
                timerCortina.stop();
            }
        });
        timerCortina.setInitialDelay(650);
        timerCortina.start();

        animacaoTitle = new Timer(16, e -> {
            tempo += 0.05;
            lblTitle.setLocation(0, (int) (Math.sin(tempo) * 20));
        });
        animacaoTitle.start();
    }

    private void pararMenu() {
        if (musicaMenu != null) {
            musicaMenu.stop();
            musicaMenu.close();
        }
        if (animacaoTitle != null) {
            animacaoTitle.stop();
        }
    }

    private void tocarMusica(String caminho) {
        try {
            AudioInputStream audio = AudioSystem
                    .getAudioInputStream(getClass().getResource("/Musicas/Result Theme.wav"));
            musicaMenu = AudioSystem.getClip();
            musicaMenu.open(audio);
            musicaMenu.loop(Clip.LOOP_CONTINUOUSLY);
            musicaMenu.start();
        } catch (Exception e) {
            System.out.println("Erro ao tocar música do menu: " + e.getMessage());
        }
    }
}
