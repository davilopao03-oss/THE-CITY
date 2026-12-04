package visao;

import javax.swing.*;

import dao.SaveGameDAO;
import modelo.SaveGame;

import javax.sound.sampled.*;

public class TheMenu extends JPanel {

    private double tempo = 0;//guarda o valor para calcular o movimento do titulo
    private Clip musicaMenu;//controla a musica quando estiver no menu
    private Timer animacaoTitle;//atualiza a posição do titulo

    // Constroi a tela do menu e configura seus botões, imagens e animações.
    public TheMenu() {
        //inicia a musica em loop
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
                // Cria o botão inicial que mostra as opções de partida.
        // o botao de play
        ImageIcon PlayTheCity = new ImageIcon(getClass().getResource("/Imagens/PLAYCERTO.png"));
        JButton btnPlay = new JButton(PlayTheCity);

        int playX = (1280 - PlayTheCity.getIconWidth()) / 2;
        int playY = 470;

        btnPlay.setBounds(playX, playY, PlayTheCity.getIconWidth(), PlayTheCity.getIconHeight());
        btnPlay.setBorderPainted(false);
        btnPlay.setContentAreaFilled(false);
        btnPlay.setFocusPainted(false);
                // Essa tela fica escondida até o jogador clicar em Play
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

                // Define o que acontece quando o jogador escolhe New Game.
        btnNewGame.addActionListener(e -> {
                // Reseta essa informação para a introdução da rua poder aparecer novamente.
            BackStreetsForaApartamento.jaViuIntroRua = false;
                // Para a música e a animação antes de sair do menu.
            pararMenu();
            JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
            janela.setContentPane(new Intro());
            janela.revalidate();
            janela.repaint();
        });
                // Define o que acontece quando o jogador escolhe continuar uma partida.
        btnContinue.addActionListener(e -> {
            try {   // Procura no banco de dados o save mais recente.
                SaveGame ultimoSave = new SaveGameDAO().buscarUltimo();
                if (ultimoSave == null) {// Se não existir um save, avisa o jogador e interrompe essa ação.
                    JOptionPane.showMessageDialog(this, "Nenhum save encontrado no banco de dados!");
                    return;
                }

                pararMenu();
                JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
                    // Confere se a última área salva foi o apartamento.
                if (ultimoSave.getIdAreaAtual() == 1) {
                    // Cria o apartamento no modo de carregamento de partida salva.
                    ApartamentoDanton apt = new ApartamentoDanton(true);
                    // Recupera a posição do personagem que estava guardada no save.
                    apt.carregarPosicaoSave(ultimoSave.getPosicaoX(), ultimoSave.getPosicaoY());
                    janela.setContentPane(apt);
                } else {// Caso não seja o apartamento, cria a área externa da rua.
                    BackStreetsForaApartamento rua = new BackStreetsForaApartamento(true);
                    // Coloca o personagem nas coordenadas registradas no save.
                    rua.carregarPosicaoSave(ultimoSave.getPosicaoX(), ultimoSave.getPosicaoY());
                    janela.setContentPane(rua);
                }
                janela.revalidate();
                janela.repaint();
                // Mostra uma mensagem caso aconteça algum erro ao carregar a partida.
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar save: " + ex.getMessage());
            }
        });

        // conecta o botao para o evento diretamente em vez de fazer um actionlistener
        // gigantesco
        // Ao clicar em Play, esconde o botão e mostra as opções de partida.
        btnPlay.addActionListener(e -> {
            btnPlay.setVisible(false);
            lblSelecao.setVisible(true);
        });

        ImageIcon TheTitleCity = new ImageIcon(getClass().getResource("/Imagens/MENUTHECITYTITULO.png"));
        JLabel lblTitle = new JLabel(TheTitleCity);
        lblTitle.setBounds(0, 0, 1280, 720);
// Adiciona a tela de seleção ao fundo; ela começa invisível.
        lblFundo.add(lblSelecao);
        lblFundo.add(lblCortinaEsq);
        lblFundo.add(lblCortinaDir);
        lblFundo.add(btnPlay);// Coloca o botão Play
        lblFundo.add(lblTitle); // Adiciona o título por cima
        add(lblFundo); // Adiciona o menu completo ao painel que será exibido

        Timer timerCortina = new Timer(16, null);
        timerCortina.addActionListener(e -> {
            int xEsq = lblCortinaEsq.getX();
            int xDir = lblCortinaDir.getX();
            // Enquanto a cortina esquerda não chegar ao limite, continua a animação.
            if (xEsq > -210) {
                    // Move a cortina esquerda para fora da tela e a direita para o lado oposto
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
            // O seno faz o título subir e descer suavemente
            lblTitle.setLocation(0, (int) (Math.sin(tempo) * 20));
        });
        animacaoTitle.start();
    }
        // Encerra a música e a animação quando o jogador sai do menu.
    private void pararMenu() {
        if (musicaMenu != null) {// Só tenta parar a música se o áudio tiver sido carregado
            musicaMenu.stop();
            musicaMenu.close();
        } // Verifica se o timer existe antes de interromper a animação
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