package visao;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import modelo.Dialogo;

public class CaixaDialogo {

    private JLabel lblcaixaNome, lblNome, lblCaixa, lblTexto;
    private Timer timerTexto;
    private List<Dialogo> falas;
    private int falaAtual = 0;
    private int letraAtual = 0;
    private boolean ativo = false;
    private Runnable aoTerminar;
    private javax.sound.sampled.Clip vozAtual;
    private List<String> audios;

    public CaixaDialogo(JPanel painel) {
        // Placa do nome do personagem
        ImageIcon NomeEmSi = new ImageIcon(getClass().getResource("/Imagens/CaixaNome.png"));
        Image imgNome = NomeEmSi.getImage().getScaledInstance(240, 104, Image.SCALE_FAST);
        lblcaixaNome = new JLabel(new ImageIcon(imgNome));
        lblcaixaNome.setBounds(55, 425, 240, 104);
        lblcaixaNome.setLayout(null);

        lblNome = new JLabel("", SwingConstants.CENTER);
        lblNome.setBounds(85, 42, 145, 42);
        lblNome.setForeground(new Color(235, 220, 190));
        lblcaixaNome.add(lblNome);

        // Caixa principal do diálogo
        ImageIcon CaixaEmSi = new ImageIcon(getClass().getResource("/Imagens/CaixaParteDialogo.png"));
        Image imgCaixa = CaixaEmSi.getImage().getScaledInstance(1160, 180, Image.SCALE_FAST);
        lblCaixa = new JLabel(new ImageIcon(imgCaixa));
        lblCaixa.setBounds(80, 500, 1160, 180);
        lblCaixa.setLayout(null);

        lblTexto = new JLabel("");
        lblTexto.setBounds(45, 32, 1070, 120);
        lblTexto.setForeground(new Color(235, 220, 190));
        lblTexto.setVerticalAlignment(SwingConstants.TOP);
        lblCaixa.add(lblTexto);

        // Carrega as fontes
        try {
            Font fonteNome = Font.createFont(Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/Fontes/NotoSansDisplay_SemiCondensed-ExtraBold.ttf"))
                    .deriveFont(22f);
            lblNome.setFont(fonteNome);

            Font fonteTexto = Font.createFont(Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/Fontes/NotoSansDisplay_SemiCondensed-Regular.ttf"))
                    .deriveFont(24f);
            lblTexto.setFont(fonteTexto);
        } catch (Exception e) {
            lblNome.setFont(new Font("SansSerif", Font.BOLD, 22));
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 24));
        }

        lblcaixaNome.setVisible(false);
        lblCaixa.setVisible(false);

        painel.add(lblcaixaNome);
        painel.add(lblCaixa);

        timerTexto = new Timer(30, e -> {
            if (!ativo || falas == null)
                return;
            String fraseCompleta = falas.get(falaAtual).getTexto();
            if (letraAtual < fraseCompleta.length()) {
                letraAtual++;
                lblTexto.setText("<html>" + fraseCompleta.substring(0, letraAtual) + "</html>");
            } else {
                timerTexto.stop();
            }
        });

        lblCaixa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                avancar();
            }
        });
    }

    

    public void iniciar(List<Dialogo> falas, Color corTexto, Runnable aoTerminar) {
        iniciar(falas, null, corTexto, aoTerminar);
    }

    
    public void iniciar(List<Dialogo> falas, List<String> audios, Color corTexto, Runnable aoTerminar) {
        if (falas == null || falas.isEmpty()) return;
        this.falas = falas;
        this.audios = audios;
        this.falaAtual = 0;
        this.letraAtual = 0;
        this.aoTerminar = aoTerminar;
        this.ativo = true;

        lblTexto.setForeground(corTexto);
        lblTexto.setText("");
        atualizarNome();
        tocarVoz(0);
        lblCaixa.setVisible(true);
        timerTexto.start();
    }

    public void avancar() {
        if (!ativo)
            return;
        String fraseCompleta = falas.get(falaAtual).getTexto();

        if (letraAtual < fraseCompleta.length()) {
            timerTexto.stop();
            letraAtual = fraseCompleta.length();
            lblTexto.setText("<html>" + fraseCompleta + "</html>");
            return;
        }

        falaAtual++;
        if (falaAtual < falas.size()) {
            letraAtual = 0;
            lblTexto.setText("");
            tocarVoz(falaAtual);
            atualizarNome();
            timerTexto.start();
        } else {
            ativo = false;
            pararVoz();
            lblcaixaNome.setVisible(false);
            lblCaixa.setVisible(false);
            if (aoTerminar != null) {
                aoTerminar.run();
            }
        }
    }

    private void atualizarNome() {
        Dialogo d = falas.get(falaAtual);
        if (d.getNpc() != null) {
            lblNome.setText(d.getNpc().getNome());
            lblcaixaNome.setVisible(true);
        } else {
            lblcaixaNome.setVisible(false);
        }
    }

    public boolean isAtivo() {
        return ativo;
    }

    private void tocarVoz(int indice) {
        pararVoz();
        if (audios == null || indice >= audios.size() || audios.get(indice) == null) return;
        try {
            javax.sound.sampled.AudioInputStream audio = javax.sound.sampled.AudioSystem.getAudioInputStream(
                    getClass().getResource(audios.get(indice)));
            vozAtual = javax.sound.sampled.AudioSystem.getClip();
            vozAtual.open(audio);
            vozAtual.start();
        } catch (Exception e) {
            System.out.println("Dublagem não encontrada: " + audios.get(indice));
        }
    }

    private void pararVoz() {
        if (vozAtual != null) {
            vozAtual.stop();
            vozAtual.close();
        }
    }
}