package visao;

import javax.swing.*;

import modelo.Objeto;

import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Comentarios feito por Davi Lopes

public class MovimentacaoDanton {

    private int x, y; // guarda a posição X e Y do danton na tela

    private final int velocidade; // controla quantos pixels ele se meche,
    // é final porque a velocidade não muda quando é criada.

    private JLabel lblSprite; // Mostra o sprite atual que ele está usando

    private ImageIcon[] animFrente, animCostas, animDireita, animEsquerda;
    // 4 vetores de 4 imagens cada um guardando
    // uma parte da animação(exemplo disso seria
    // : Idle, passo 1, Idle, passo 2, e fica repetindo para fazer a ilusão de
    // movimento )

    private String direcaoAtual = "FRENTE"; // ele lembra qual é o lado que Danton estava olhando,
    // tipo eu estou andando para frente, então o idle vai ficar de frente

    private int frameAnimacao = 0; // indica qual dos quadros
    // o vetor vai ter que olhar para exibir na tela

    private int contadorTicks = 0;// Conta os frames do jogo em si (coloquei 16 milisegundos cada)
    // se passaram para o codigo saber qual é o momento certo de trocar de passo

    private Set<String> teclasPressionadas = new HashSet<>(); // guarda o nome das teclas seguradas
    // no momento(agente usa set para evitar duplicar o W varias vezes enquanto o
    // jogador segura a tecla)

    private List<Rectangle> pisosCaminhaveis; // retângulos onde o Danton PODE andar.
    // Fora deles ele não se move.
    // Os móveis ficam na lista objetos, que está logo abaixo

    private List<Objeto> objetos;
    // os movéis da cena, tipo mesa, cadeira, etc.
    // cada um com nome e se é interativo.
    // Vêm da classe Objeto, a do banco de dados do SQL.

    private java.util.Map<Integer, Rectangle> hitboxes; // Liga cada objeto (pelo IdObjeto)
    // ao retangulo que ele ocupa na tela, e dentro desse retangulo o Danton não
    // pode pisar
    // agora as hitboxes ficam na Area em si, não no banco de dados

    private Runnable aoInteragir; // Disapara a ação desejada quando ele interage(tecla Z)
    // usa o getObjetoInteragir() para com qual objeto ele interagiu

    private boolean travado = false; // Trava o Danton quando tiver uma tela de dialogo presente

    private Runnable aoMover;// Ação que a classe chama a cada atualização do Danton,
    // ele não checa nada. Quem verifica se ele pisou numa porta ou no fim de um
    // corredor é o código da
    // cena, usando getPes()

    private KeyEventDispatcher dispatcher; // o "espião" que a gente coloca no grande irmão (FocusManager)
    // para receber as teclas. Guardado num atributo para o parar() conseguir
    // removê-lo quando a cena acabar

    private boolean zSegurado = false;// evita repetir a interação enquanto o Z continua apertado.
    // Sem isso, algum infeliz poderia chamar o Z varias vezes caso ele queira
    // segurar o Z por
    // algum motivo

    public MovimentacaoDanton(JPanel painelTeclado, int xInicial, int yInicial, int alturaSprite, int velocidade,
            List<Rectangle> pisosCaminhaveis, Runnable aoMover) {
        this.x = xInicial;
        this.y = yInicial;
        this.velocidade = velocidade;
        this.pisosCaminhaveis = pisosCaminhaveis;
        this.aoMover = aoMover;
        // Todas as de cima servem para salvar todos os valores recebidos de fora dentro
        // dos atributos
        // da Clase

        ImageIcon frenteIdle = carregarSprite("/Imagens/AndarFrente_0002.png", alturaSprite);
        ImageIcon frenteWalk1 = carregarSprite("/Imagens/AndarFrente_0001.png", alturaSprite);
        ImageIcon frenteWalk2 = carregarSprite("/Imagens/AndarFrente_0003.png", alturaSprite);

        ImageIcon BackIdle = carregarSprite("/Imagens/BackSprite_0001.png", alturaSprite);
        ImageIcon BackWalk1 = carregarSprite("/Imagens/BackSprite_0002.png", alturaSprite);
        ImageIcon BackWalk2 = carregarSprite("/Imagens/BackSprite_0003.png", alturaSprite);

        ImageIcon direitaIdle = carregarSprite("/Imagens/SpriteDireito_0001.png", alturaSprite);
        ImageIcon direitaWalk1 = carregarSprite("/Imagens/SpriteDireito_0003.png", alturaSprite);
        ImageIcon direitaWalk2 = carregarSprite("/Imagens/SpriteDireito_0002.png", alturaSprite);

        ImageIcon esquerdaIdle = carregarSprite("/Imagens/SpriteEsquerdo_0001.png", alturaSprite);
        ImageIcon esquerdaWalk1 = carregarSprite("/Imagens/SpriteEsquerdo_0002.png", alturaSprite);
        ImageIcon esquerdaWalk2 = carregarSprite("/Imagens/SpriteEsquerdo_0003.png", alturaSprite);
        // Eu acho que as de cima são bem auto-explicatorias, elas carregam os sprites
        // de andar necessarios
        // objetos, hitboxes e aoInteragir não vêm aqui, são colocados depois pelos
        // setters.

        animFrente = new ImageIcon[] { frenteIdle, frenteWalk1, frenteIdle, frenteWalk2 };
        animCostas = new ImageIcon[] { BackIdle, BackWalk1, BackIdle, BackWalk2 };
        animDireita = new ImageIcon[] { direitaIdle, direitaWalk1, direitaIdle, direitaWalk2 };
        animEsquerda = new ImageIcon[] { esquerdaIdle, esquerdaWalk1, esquerdaIdle, esquerdaWalk2 };
        // Coloca a ordem que precisa para fazer as coisas andarem

        lblSprite = new JLabel(frenteIdle); // cria os sprites começando com o Danton sempre olhando
        // de frente
        lblSprite.setBounds(x, y, frenteIdle.getIconWidth(), frenteIdle.getIconHeight()); // define
        // a posição inical e o tamanho exato do personagem (a caixa de sprite)

        configurarTeclas();
        // usa o metodo configurarTeclas para ativar os atalhos do teclado
        // exemplo seria W,A,S,D, etc
    }

    public JLabel getSprite() {
        return lblSprite;
    }// Entrega o Jlabel dos sprites do Danton para a tela poder
     // lblAreaExemplo.add(), praticamente
     // colocar ele no cenario

    public Point getPes() {
        return new Point(x + lblSprite.getWidth() / 2, y + lblSprite.getHeight() - 6);
    }// calcula o ponto central da base dos pés dele, praticamente a base, já que
     // o tamanho dos sprites podem ser alterado, eu coloquei uma conta para ser mais
     // flexivel
     // x + metade da largura (widht / 2), e Y + altura (height) - 6, para deixar que
     // o danton
     // possa passar por cima de paredes baixas

    public int getX() {
        return x;
    }// acho que é auto explicatorio. ele devolve a pos X para salvar no SQL

    public int getY() {
        return y;
    }// mais um obvio. ele devolve a pos Y para salvar no SQL

    // public void atualizar é praticamente o coração do movimento, a parte mais
    // importante
    public void atualizar() {
        if (travado)
            return;
        int dx = 0; // zera o deslocamento do X daquele frame antes de ler o teclado
        int dy = 0; // zera o deslocamento do Y daquele frame antes de ler o teclado
        // é importante, já que sem eles ele ia acumular o movimento infinatemente
        // isso ajuda ele parar na hora que solta a tecla

        boolean andando = false;
        // vira true se alguma tecla de movimento está apertada neste tick
        // também serve para decidir se a animação dos passos roda ou ele fica no idle

        if (teclasPressionadas.contains("W") || teclasPressionadas.contains("UP")) {
            dy -= velocidade;
            direcaoAtual = "COSTAS";
            andando = true;
        }
        if (teclasPressionadas.contains("S") || teclasPressionadas.contains("DOWN")) {
            dy += velocidade;
            direcaoAtual = "FRENTE";
            andando = true;
        }
        if (teclasPressionadas.contains("A") || teclasPressionadas.contains("LEFT")) {
            dx -= velocidade;
            direcaoAtual = "ESQUERDA";
            andando = true;
        }
        if (teclasPressionadas.contains("D") || teclasPressionadas.contains("RIGHT")) {
            dx += velocidade;
            direcaoAtual = "DIREITA";
            andando = true;
        } // as contas são para somar, ou subtrair os pixels para que Danton consiga se
          // mover
          // e as teclas precionadas eu acho que já se explicam, elas acionam a ação
          // quando
          // são apertadas

        // Normaliza velocidade diagonal (evita andar 1.41x mais rápido na diagonal)
        if (dx != 0 && dy != 0) {
            dx = (int) Math.round(dx * 0.7071);
            dy = (int) Math.round(dy * 0.7071);
        } // agora a conta mais chata
          // Por causa do teorema de pitagoras, andar quatro pixels para cima e quatro
          // pixeis para o lado
          // faz o Danton se mover 1.41x mais rápido (andar 4 e 4 dá cerca de 5,66
          // pixels, e não 4).
          // Multiplicando cada eixo por 0.7071, com velocidade 4 cada eixo anda 2.83
          // pixels,
          // que o Math.round arredonda para 3

        if (andando) {
            contadorTicks++;
            if (contadorTicks >= 8) {
                frameAnimacao = (frameAnimacao + 1) % 4;
                contadorTicks = 0;
            }
            lblSprite.setIcon(pegarCicloAtual()[frameAnimacao]);
        } else {
            frameAnimacao = 0;
            contadorTicks = 0;
            lblSprite.setIcon(pegarCicloAtual()[0]);
        } // o if andando checa se ele está em movimento (16 milisegundos), e a cada 8
          // frames ele muda
          // de sprite enquanto anda,(como dito antes, Idle, Andar1, Idle, Andar2), e
          // graças
          // a divisão ((frameAnimacao + 1) % 4, (no primeiro ano vemos que % serve para
          // ver o resto
          // da divisao)
          // então 1 % 4 sobra um (walk1)
          // 2 % 4 sobra dois (idle)
          // 3 % 4 sobra tres (walk2)
          // 4 % 4 sobra 0 (idle denovo)

        int proxX = x + dx;
        Point pesX = new Point(proxX + lblSprite.getWidth() / 2, y + lblSprite.getHeight() - 6);
        for (Rectangle piso : pisosCaminhaveis) {
            if (piso.contains(pesX) && !bateuObjetos(pesX)) {
                x = proxX;
                break;
            }
        } // calcula qual é a proxima posição horizontal (x) do danton (x atuak +
          // descolamento do x)
          // o new Point serve para criar um ponto invisivel bem nos pés de Danton usando
          // a mesma conta
          // mostrada anteriormente no getPes, agente usa isso para que a cabeça possa
          // sobrepor a parede
          // do fundo, dando a sensação de 2D, o Rectangle piso : pisosCaminhaveis é para
          // checar se pode andar se o ponto dos pés está dentro de um piso e fora das
          // hitboxes dos
          // objetos.
          // Se não estiver, a posição não muda, então não precisa de else

        int proxY = y + dy;
        Point pesY = new Point(x + lblSprite.getWidth() / 2, proxY + lblSprite.getHeight() - 6);
        for (Rectangle piso : pisosCaminhaveis) {
            if (piso.contains(pesY) && !bateuObjetos(pesY)) {
                y = proxY;
                break;
            }
        } // Repete o mesmo passo so que para o Y

        lblSprite.setLocation(x, y);

        if (aoMover != null) {
            aoMover.run();
        } // meche o Jlabel do Danton (os sprites) nas cordenadas mostradadas pelos
          // metodos anteriores
    }

    private ImageIcon[] pegarCicloAtual() {
        switch (direcaoAtual) {
            case "COSTAS":
                return animCostas;
            case "ESQUERDA":
                return animEsquerda;
            case "DIREITA":
                return animDireita;
            default:
                return animFrente;
        }// esse metedo de switch case serve para devolver o vetor que foi escolhido
         // durante a movimentação
         // aonde o Danton esta olhando, o switch case le o caso, por exemplo "ESQUERDA"
         // e usa para retornar
         // o vetor daquele caso
    }

    private boolean bateuObjetos(Point pes) {
        if (objetos == null || hitboxes == null)
            return false;
        for (Objeto obj : objetos) {
            Rectangle hitbox = hitboxes.get(obj.getIdObjeto()); // acha a hitbox pelo id
            if (hitbox != null && hitbox.contains(pes))
                return true;
        }
        return false;
    }// devolve true se os pés está dentro de uma hitbox de algum objeto, ele acha
     // a hitbox na Area usando o proprio id dos objetos, e se o objeto não tiver
     // hitbox (null)
     // ele é ignorado mesmo

    public Objeto getObjetoInterativoProximo() {
        if (objetos == null || hitboxes == null)
            return null;
        Point pes = getPes();
        for (Objeto obj : objetos) {
            Rectangle hitbox = hitboxes.get(obj.getIdObjeto());
            if (hitbox == null || !obj.getInterativo())
                continue;
            Rectangle zona = new Rectangle(hitbox);
            // cópia, para o grow aumentar só ela e não a hitbox original do Map
            zona.grow(15, 15);
            if (zona.contains(pes))
                return obj;
        }
        return null;
    }// descobre qual objeto interativo está encostado no Danton, ou devolve null se
     // não houver.
     // O Danton não consegue pisar dentro da hitbox (quem impede isso é o
     // bateuObjetos), então
     // testar se os pés estão dentro dela nunca daria certo. Por isso o
     // zona.grow(15, 15) cria
     // um retângulo 15 pixels maior para cada lado: a faixa que sobra em volta do
     // móvel é onde
     // ele fica "encostado" no objeto e pode interagir.

    private ImageIcon carregarSprite(String caminho, int alturaDesejada) {
        java.net.URL url = getClass().getResource(caminho);
        if (url == null) {
            System.out.println("ERRO: Sprite não encontrado: " + caminho);
            return new ImageIcon();
        }
        ImageIcon raw = new ImageIcon(url);
        int larguraProporcional = (raw.getIconWidth() * alturaDesejada) / raw.getIconHeight();
        Image scaled = raw.getImage().getScaledInstance(larguraProporcional, alturaDesejada, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }// serve como um carregador de sprites seguro, que não quebre o codigo inteiro
     // caso não ache o sprite
     // getResource é para achar os sprites no Resource de Imagens
     // if(url == null) é a proteção caso minha cabeça não coloque os nomes dos
     // sprites certos na hora
     // de pegar o caminho para o Resource, então ele devolve um icone vazio em vez
     // disso
     // a linha apos isso(a partir da larguraProporcional ate imageIcon(Scaled)) usa
     // uma regra de tres
     // usando como referencia o tamanho original do próprio arquivo PNG do sprite
     // raw.getIconwidth e Height
     // junto com a altura desejada para achar a larguraProporcional.
     // o scale_smooth mistura os pixeis do png e suavisa as bordas, o que ajuda para
     // diminuir os sprites
     // agora o seu contrario SCALE_FAST é bom para aumentar os sprites

    private java.util.Map<String, Timer> timersSoltar = new java.util.HashMap<>();
    // cria uma "agenda" onde cada direção guarda um conometro(timer) proprio. ele
    // existe so para
    // segurar a soltura da tecla por 40 milisegundos e evita um bug onde o Danton
    // fica deslizando igual uma estatua e travando o movimento
    // por causa do soltou falso do auto-repeat

    private void configurarTeclas() {
        dispatcher = (e -> {
            String tecla = null;
            int code = e.getKeyCode();
            // O e é um KeyEvent, praticamente o alerta que o java manda toda hora que uma
            // tecla
            // é apertada, então ele devolve um numero inteiro que identifica a tecla
            // apertada
            // cada um tem o seu numero, tipo W tem 87, a seta de cima é 38
            // e assim vai indo, não precisa colocar os numeros porque o java já tem
            // constantes
            // com o nome deles, chamda de VIRTUAL KEYS ou VK
            // Obs: caso pergunten porque getKeyCode e não Char é porque se alguem seguraria
            // Shift
            // ele devolviria W e não w, o que faz com que o codigo de um bug.
            // mas com o getKeyCode ele trata o W e w como o mesmo caso já que tem o mesmo
            // codigo
            // POR FAVOR NÃO CONFUDAM COM e.getID() ele respondem o que aconteceu com a
            // tecla
            // se foi apertada ou soltada, ou se ainda está segurando

            // as de baixo perguntam qual tecla foi apertada, se for W por exemplo ele vai
            // para cima
            // não precisa se preucupar usando as duas teclas ao mesmo tempo, ele so faz uma
            // movimentação
            // engraçada para o Danton, não muda na gameplay em si
            if (code == java.awt.event.KeyEvent.VK_W || code == java.awt.event.KeyEvent.VK_UP)
                tecla = "UP";
            if (code == java.awt.event.KeyEvent.VK_S || code == java.awt.event.KeyEvent.VK_DOWN)
                tecla = "DOWN";
            if (code == java.awt.event.KeyEvent.VK_A || code == java.awt.event.KeyEvent.VK_LEFT)
                tecla = "LEFT";
            if (code == java.awt.event.KeyEvent.VK_D || code == java.awt.event.KeyEvent.VK_RIGHT)
                tecla = "RIGHT";
            if (code == java.awt.event.KeyEvent.VK_Z) {
                if (e.getID() == java.awt.event.KeyEvent.KEY_PRESSED && !zSegurado && !travado) {
                    // o Z é a tecla de interagir. So dispara a ação se a tecla foi apertada
                    // (KEY_PRESSED), se o Z não estava segurado (!zSegurado, para não repetir
                    // enquanto o dedo continua na tecla) e se o Danton não está travado
                    // (!travado, um exemplo seria por causa de um dialogo).
                    // Quando dispara, marca zSegurado como true e roda a ação que
                    // a cena colocou no aoInteragir
                    zSegurado = true;
                    if (aoInteragir != null)
                        aoInteragir.run();
                } else if (e.getID() == java.awt.event.KeyEvent.KEY_RELEASED) {
                    zSegurado = false;
                    // soltou o Z: libera para a próxima interação. Esse ramo roda sempre,
                    // mesmo travado, senão o zSegurado ficaria preso em true
                }
                return false;
                // false quer dizer que o espião não some com a tecla: o evento segue
                // normalmente, o Z só foi anotado
            }

            if (tecla == null)
                return false;
            final String teclaFinal = tecla; 
            // dentro de uma expressão lambda (tem que ser final para uma lambda)
            // (ou que não mude depois de receber valor).
            // A variável tecla muda nos if de cima, por isso criamos uma cópia fixa

            if (e.getID() == java.awt.event.KeyEvent.KEY_PRESSED) {
                if (timersSoltar.containsKey(teclaFinal)) {
                    timersSoltar.get(teclaFinal).stop();
                }
                teclasPressionadas.add(teclaFinal);
                // usada quando a tecla é apertada (vista pela KEY_PRESSED)
                // se o cronometro de 40ms para remover aquela teclas(timerSoltar) aperecer
                // ele manda .stop() na hora por que o jogador ainda está precionando a tecla
                // então ele manda teclaFinal para o atualizar() usando teclasPressionadas
                // para saber que o Danton deve se mover

            } else if (e.getID() == java.awt.event.KeyEvent.KEY_RELEASED) {
                Timer t = new Timer(40, ev -> teclasPressionadas.remove(teclaFinal));
                t.setRepeats(false);
                timersSoltar.put(teclaFinal, t);
                t.start();
            }
            return false;
            // aqui é caso a tecla seja solta, ele tem um timer de 40 ms que roda uma unica
            // vez
            // se for o auto_repeat que manda um soltar falso, ele manda um KEY_PRESSED novo
            // e ignora
            // o timer, se a pessoa realmente tirou o dedo os 40ms acabam e
            // teclasPressionadas.remove(teclaFinal) faz o Danton parar

        });
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
        // FocusManager é tipo o grande irmão de 1984, ele sempre checa as teclas.
        // toda vez que qualquer tecla for apertada ou solta no jogo, ele manda o Java
        // o "e" (evento) para dentro desse bloco, mesmo que você já tenha apertado a
        // tecla antes
        // o Dispatcher é registrado aqui no FocusManager e guardado no atributo
        // para o parar() poder remover o Dispatcher.
    }

    public void setObjetos(List<Objeto> Objeto, java.util.Map<Integer, Rectangle> hitboxes) {
        this.objetos = Objeto;
        this.hitboxes = hitboxes;
    } // setter que recebe os objetos da Area e o Map com a hitbox de cada um (sem
      // esquecer
      // que as hitboxes são pegas pelo idObjeto)

    public void setAoInteragir(Runnable aoInteragir) {
        this.aoInteragir = aoInteragir;
    } // setter que define o que acontece ao apertar Z

    public void setTravado(boolean travado) {
        this.travado = travado;
        if (travado) {
            frameAnimacao = 0;
            contadorTicks = 0;
            lblSprite.setIcon(pegarCicloAtual()[0]);
        }
    }// trava o movimento, tipo durante um dialogo por exemplo ou cena, e volta no
     // quadro idle, parando
     // a animação e o contador de ticks

    public void parar() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(dispatcher);
        for (Timer t : timersSoltar.values()) {
            t.stop();
        }
        teclasPressionadas.clear();
    }// remove o dispatcher do FocusManager e para os timers. Esse método precisa
     // rodar
     // quando a cena acabar (quem manda ele rodar é o código da cena)

    public void setPosicao(int x, int y) {
        this.x = x;
        this.y = y;
        lblSprite.setLocation(x, y);
    }
}