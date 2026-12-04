package visao;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

import controle.ControleSave;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.Area;
import modelo.Dialogo;
import modelo.Objeto;
import modelo.Npc;


//Comentarios feitos por Davi Casagrande

/**
 * Essa classe monta a cena do apartamento do Danton.
 * Aqui ficam o cenário, os objetos que podem ser examinados, os diálogos,
 * a música e a ligação com a próxima parte do jogo.
 */
public class ApartamentoDanton extends JPanel {

    // true mostra as caixas coloridas para eu saber o que eu errei.
    private static final boolean DEBUG = true;

    private MovimentacaoDanton danton;
    private Timer gameLoop;
    private Clip musicaIntro;
    private boolean trocandoCena = false;
    private Map<Integer, List<Dialogo>> dialogosObjetos = new HashMap<>();
    private Map<Integer, List<String>> audiosObjetos = new HashMap<>();
    private final ControleSave ControleSave = new ControleSave();

    // Esse construtor prepara o apartamento inteiro.
    // voltando indica se o personagem está entrando aqui pela primeira vez
    // ou se está retornando .
    public ApartamentoDanton(boolean voltando) {
        //
        setLayout(null);
        setBackground(Color.BLACK); // para que não sobre nenhuma parte transparente
        CaixaDialogo caixaDialogo = new CaixaDialogo(this);

        // background do apartamento, a cabeça de tudo praticamente
        // getResource procura o arquivo dentro da pasta de recursos.
        ImageIcon ApartamentoEmSi = new ImageIcon(getClass().getResource("/Imagens/apartamentoCompleto.png"));
        Image ApartImage = ApartamentoEmSi.getImage().getScaledInstance(1280, 360, Image.SCALE_FAST);
        JLabel lblApartamento = new JLabel(new ImageIcon(ApartImage));
        lblApartamento.setBounds(0, 180, 1280, 360);
        lblApartamento.setLayout(null);

        // sofa
        ImageIcon SofaEmSi = new ImageIcon(getClass().getResource("/Imagens/sofa.png"));
        Image ApartSofa = SofaEmSi.getImage().getScaledInstance(127, 85, Image.SCALE_FAST);
        JLabel lblSofa = new JLabel(new ImageIcon(ApartSofa));
        lblSofa.setBounds(570, 43, 127, 85);

        // mesa
        ImageIcon MesaEmSi = new ImageIcon(getClass().getResource("/Imagens/mesa.png"));
        Image ApartMesa = MesaEmSi.getImage().getScaledInstance(112, 92, Image.SCALE_FAST);
        JLabel lblMesa = new JLabel(new ImageIcon(ApartMesa));
        lblMesa.setBounds(575, 200, 112, 92);

        // Planta
        ImageIcon PlantaEmSi = new ImageIcon(getClass().getResource("/Imagens/plant.png"));
        Image ApartPlant = PlantaEmSi.getImage().getScaledInstance(42, 68, Image.SCALE_FAST);
        JLabel lblPlant = new JLabel(new ImageIcon(ApartPlant));
        lblPlant.setBounds(365, 88, 42, 68);

        // cabideiro (o negocio de guardar chapeu, finalmente achei o nome)
        ImageIcon GuardaChapeuEmSi = new ImageIcon(getClass().getResource("/Imagens/ngcdepochapeu.png"));
        Image ApartGuardaChapeu = GuardaChapeuEmSi.getImage().getScaledInstance(48, 105, Image.SCALE_FAST);
        JLabel lblGuardaChapeu = new JLabel(new ImageIcon(ApartGuardaChapeu));
        lblGuardaChapeu.setBounds(760, 43, 48, 105);

        // privada
        ImageIcon PrivadaEmSi = new ImageIcon(getClass().getResource("/Imagens/Privada.png"));
        Image ApartPrivada = PrivadaEmSi.getImage().getScaledInstance(48, 105, Image.SCALE_FAST);
        JLabel lblPrivada = new JLabel(new ImageIcon(ApartPrivada));
        lblPrivada.setBounds(240, 72, 48, 74);

        // geladeira
        ImageIcon GeladeiraEmSi = new ImageIcon(getClass().getResource("/Imagens/geladeira.png"));
        Image ApartGeladeira = GeladeiraEmSi.getImage().getScaledInstance(62, 118, Image.SCALE_FAST);
        JLabel lblGeladeira = new JLabel(new ImageIcon(ApartGeladeira));
        lblGeladeira.setBounds(918, 28, 62, 118);

        ImageIcon BalcaoEmSi = new ImageIcon(getClass().getResource("/Imagens/Balcao.png"));
        Image ApartBalcao = BalcaoEmSi.getImage().getScaledInstance(245, 78, Image.SCALE_FAST);
        JLabel lblBalcao = new JLabel(new ImageIcon(ApartBalcao));
        lblBalcao.setBounds(1050, 68, 245, 78);

        // chuveiro
        ImageIcon ChuveiroEmSi = new ImageIcon(getClass().getResource("/Imagens/chuveiro.png"));
        Image ApartChuveiro = ChuveiroEmSi.getImage().getScaledInstance(150, 122, Image.SCALE_FAST);
        JLabel lblChuveiro = new JLabel(new ImageIcon(ApartChuveiro));
        lblChuveiro.setBounds(-10, 10, 150, 140);

        // fogao
        ImageIcon FogaoEmSi = new ImageIcon(getClass().getResource("/Imagens/Fogao.png"));
        Image ApartFogao = FogaoEmSi.getImage().getScaledInstance(72, 72, Image.SCALE_FAST);
        JLabel lblFogao = new JLabel(new ImageIcon(ApartFogao));
        lblFogao.setBounds(1200, 250, 72, 72);

        List<Rectangle> pisos = List.of(
                new Rectangle(5, 80, 355, 270), // Banheiro
                new Rectangle(350, 145, 70, 160), // Passagem esquerda
                new Rectangle(400, 70, 455, 285), // Sala
                new Rectangle(855, 120, 70, 190), // Passagem direita
                new Rectangle(915, 110, 360, 215) // Cozinha
        ); // lista onde o Danton pode andar pelo apartamento, se não ele so voa para o
           // além.

        Rectangle zonaPorta = new Rectangle(1240, 150, 35, 120);

        // Objetos e hitboxes abaixo

        // a Area do apartamento (id 1 na tabela Area), usada para criar os objetos
        Area areaApartamento = new Area();
        areaApartamento.setIdArea(1);

        // cada Objeto é como uma linha da tabela Objeto no sql. id, nome, se é
        // interativo e a área
        List<Objeto> objetos = new ArrayList<>();
        objetos.add(new Objeto(1, "Sofá", true, areaApartamento));
        objetos.add(new Objeto(2, "Mesa", true, areaApartamento));
        objetos.add(new Objeto(3, "Vaso", true, areaApartamento));
        objetos.add(new Objeto(4, "Cabideiro", true, areaApartamento));
        objetos.add(new Objeto(5, "Privada", true, areaApartamento));
        objetos.add(new Objeto(6, "Chuveiro", true, areaApartamento));
        objetos.add(new Objeto(7, "Geladeira", true, areaApartamento));
        objetos.add(new Objeto(8, "Balcao", true, areaApartamento));
        objetos.add(new Objeto(9, "Fogao", true, areaApartamento));

        // liga cada objeto (pelo idObjeto) a sua hitbox.
        // O segundo número do base() é a altura da base do móvel, contada de baixo para
        // cima
        Map<Integer, Rectangle> hitboxes = new HashMap<>();
        hitboxes.put(1, base(lblSofa, 80));
        hitboxes.put(2, base(lblMesa, 90));
        hitboxes.put(3, base(lblPlant, 40));
        hitboxes.put(4, base(lblGuardaChapeu, 90));
        hitboxes.put(5, base(lblPrivada, 90));
        hitboxes.put(6, base(lblChuveiro, 90));
        hitboxes.put(7, base(lblGeladeira, 100));
        hitboxes.put(8, base(lblBalcao, 50));
        hitboxes.put(9, base(lblFogao, 80));

        // Danton
        danton = new MovimentacaoDanton(this, voltando ? 1110 : 570, voltando ? 90 : 34, 115, 4, pisos, () -> {
            if (zonaPorta.contains(danton.getPes())) {
                irParaProximaCena();
            }
        });
        // Passo os objetos e suas hitboxes para o controlador, para ele conseguir
        // verificar colisões e descobrir com qual objeto o jogador pode interagir.
        danton.setObjetos(objetos, hitboxes);

        registrarDialogo(1,
                List.of("Como eu queria voltar a domir, Eu ainda estou tonto pelo tanto que eu dormi..",
                        "Nah esquece, se eu fizese isso eu nunca voltaria, eu ainda tenho trabalho para fazer"),
                List.of("/Dublagems/SofaDanton1.wav", "/Dublagems/SofaDanton1.wav"));
        registrarDialogo(2,
                List.of("Uma mesa de madeira simples.", "Não tem nada em cima dela agora."),
                List.of("/Dublagems/DantonMesa1.wav", "/Dublagems/CarmenFrase3.wav"));

        registrarDialogo(3,
                List.of("minha planta favorita. Ela so não morre porque é de plastico.",
                        "Se não ela já taria morta pelo tanto que eu esqueco dela..."),
                List.of("/Dublagems/DantonPlanta1.wav", "/Dublagems/CarmenFrase4.wav"));

        registrarDialogo(4,
                List.of("Um cabideiro vazio perto da porta."),
                List.of("/Dublagems/CarmenFrase5.wav\".wav"));

        // Aqui define o que acontece quando o jogador aperta o botão de interação.
        // A função procura o objeto mais próximo e abre o diálogo dele.
        danton.setAoInteragir(() -> {
            Objeto objeto = danton.getObjetoInterativoProximo();
            if (objeto == null)
                return;

            List<String> audios = audiosObjetos.get(objeto.getIdObjeto());
            List<modelo.Dialogo> falas = dialogosObjetos.get(objeto.getIdObjeto());
            if (falas == null)
                return;
            // Trava o personagem enquanto o diálogo acontece, assim ele não anda
            // enquanto as falas estão sendo exibidas
            danton.setTravado(true);
            caixaDialogo.iniciar(falas, audios, new Color(235, 220, 190), () -> {
                danton.setTravado(false);

                if (objeto.getIdObjeto() == 1) {
                    ControleSave.salvar(1, danton.getX(), danton.getY());
                }
            });
        });

        // debugMode
        // adicionados primeiro para ficarem por cima de tudo (o primeiro a ser
        // adicionado fica na frente)
        if (DEBUG) {
            for (Rectangle piso : pisos) {
                caixaDebug(lblApartamento, piso, Color.GREEN); // onde ele pode andar
            }
            for (Objeto objeto : objetos) {
                Rectangle hitbox = hitboxes.get(objeto.getIdObjeto());
                caixaDebug(lblApartamento, hitbox, Color.BLUE); // onde ele não pode pisar
                if (objeto.getInterativo()) {
                    Rectangle zona = new Rectangle(hitbox); // cópia, para não mudar a hitbox
                    zona.grow(15, 15);
                    caixaDebug(lblApartamento, zona, Color.YELLOW); // onde o Z funciona
                    caixaDebug(lblApartamento, zonaPorta, Color.MAGENTA);
                }
            }
        }

        lblApartamento.add(danton.getSprite());
        lblApartamento.add(lblSofa);
        lblApartamento.add(lblMesa);
        lblApartamento.add(lblPlant);
        lblApartamento.add(lblGuardaChapeu);
        lblApartamento.add(lblPrivada);
        lblApartamento.add(lblChuveiro);
        lblApartamento.add(lblGeladeira);
        lblApartamento.add(lblBalcao);
        lblApartamento.add(lblFogao);
        add(lblApartamento);

        // O timer chama o atualizar() a cada 16 ms, mais ou menos 60 vezes por segundo.
        // Isso mantém a movimentação sendo atualizada mesmo quando o jogador não
        // interage
        gameLoop = new Timer(16, e -> danton.atualizar());
        gameLoop.start();
        if (voltando) {
            tocarMusica("/Musicas/ch8_Malkuth.wav");
        } else {
            danton.setTravado(true);

            Npc npcDanton = new modelo.Npc(2, "Danton", null);

            List<Dialogo> primeirasFalas = List.of(
                    new Dialogo(9, "...Mas oque?", npcDanton),
                    new Dialogo(10, "Mais um sonho estranho...", npcDanton),
                    new Dialogo(11, "Mesmo assim não deve ser nada importante, eu dormi demais essa noite", npcDanton),
                    new Dialogo(12, "Ah que legal, já é tarde, acho que eu vou estar atrasado para o meu contrato",
                            npcDanton),
                    new Dialogo(13, "Então acho melhor eu ir movendo, né?", npcDanton),
                    new Dialogo(14, "Seria realmente um droga se eu perdesse meu primeiro trabalho.", npcDanton));

            List<String> AudiosPrimeriasFalas = List.of(
                    "/Dublagems/AudioDanton1.wav",
                    "/Dublagems/AudioDanton2.wav",
                    "/Dublagems/AudioDanton3.wav",
                    "/Dublagems/AudioDanton4.wav",
                    "/Dublagems/AudioDanton5.wav",
                    "/Dublagems/AudioDanton6.wav");

            caixaDialogo.iniciar(primeirasFalas, AudiosPrimeriasFalas, new Color(235, 220, 190), () -> {
                danton.setTravado(false);
                tocarMusica("/Musicas/ch8_Malkuth.wav");
            });
        }
    }

    // cria a hitbox só com a BASE do móvel (a parte onde o Danton pisaria).
    // Ela fica 15 px mais larga de cada lado, porque a colisão testa só um ponto
    // (os pés)
    // e assim o corpo dele não entra pelos lados do móvel
    private Rectangle base(JLabel movel, int alturaBase) {
        Rectangle b = movel.getBounds();
        return new Rectangle(b.x - 15, b.y + b.height - alturaBase, b.width + 30, alturaBase);
    }

    // desenha uma caixa só com a borda colorida, para enxergar uma área durante os
    // testes
    private void caixaDebug(JLabel fundo, Rectangle area, Color cor) {
        JLabel caixa = new JLabel();
        caixa.setBounds(area);
        caixa.setBorder(BorderFactory.createLineBorder(cor, 1));
        fundo.add(caixa);
    }

    // Transforma cada texto em um objeto Dialogo e guarda os textos e áudios
    // pelo ID do objeto. O indice é o mesmo nas duas listas então a fala coicide
    // com o áudio correspondente.
    private void registrarDialogo(int idObjeto, List<String> textos, List<String> audios) {
        List<modelo.Dialogo> lista = new ArrayList<>();
        for (int i = 0; i < textos.size(); i++) {
            lista.add(new Dialogo(i + 1, textos.get(i), null));
        }
        dialogosObjetos.put(idObjeto, lista);
        audiosObjetos.put(idObjeto, audios);
    }

    public void carregarPosicaoSave(int x, int y) {
        danton.setPosicao(x, y);
    }

    // quando a cena sai da tela, para o timer e tira o despatcher do teclado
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

    // Carrega a música e deixa ela tocando em loop.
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

    // Troca o conteúdo da janela pela próxima cena.
    private void irParaProximaCena() {
        if (trocandoCena)
            return;
        trocandoCena = true;
        danton.setTravado(true);

        if (musicaIntro != null) {
            musicaIntro.stop();
            musicaIntro.close();
        }

        JFrame janela = (JFrame) SwingUtilities.getWindowAncestor(this);
        janela.setContentPane(new BackStreetsForaApartamento());
        janela.revalidate();
        janela.repaint();
    }

    public ApartamentoDanton() {
        this(false);
    }
}