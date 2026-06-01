/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
import java.io.*;
/**
 *
 * @author hanes
 */
public class MenuCanvas extends GameCanvas implements Runnable
{
    private final int FPS = 12;
    private final int TEMPO_TURNO = 1000 / FPS;
    
    private Pinotti pinottiMidlet;
    private boolean executando;
    private Graphics pincel;
    private LayerManager camadas;
    
    private Image imagemCenario, imagemTitulo, imagemMenus;
    private Sprite cenario, titulo;
    private TiledLayer menuPrincipal, menuJogadores, menuBluetooth;
    
    private int indiceAtual;
    private int[] vetorMenuAtual;
    private int[] vetorMenuPrincipal;
    private int[] vetorMenuJogadores;
    private int[] vetorMenuBluetooth;
    private int escolhaAtual;
    
    protected final int MOLDURA_SUPERIOR = 1;
    protected final int MOLDURA_INFERIOR = 2;
    protected final int PLAYER1_OUT = 3;
    protected final int PLAYER1_OVER = 4;
    protected final int PLAYERS2_OUT = 5;
    protected final int PLAYERS2_OVER = 6;
    protected final int BACK_OUT = 7;
    protected final int BACK_OVER = 8;
    protected final int INSTRUCTIONS_OUT = 9;
    protected final int INSTRUCTIONS_OVER = 10;
    protected final int PLAY_OUT = 11;
    protected final int PLAY_OVER = 12;
    protected final int QUIT_OUT = 13;
    protected final int QUIT_OVER = 14;
    protected final int SCORES_OUT = 15;
    protected final int SCORES_OVER = 16;
    protected final int SEARCH_OUT = 17;
    protected final int SEARCH_OVER = 18;
    protected final int WAIT_OUT = 19;
    protected final int WAIT_OVER = 20;

    /** Creates a new instance of JogoCanvas */
    public MenuCanvas(Pinotti pinottiMidlet)
    {
        
        super(true);
        this.pinottiMidlet = pinottiMidlet;
        camadas = new LayerManager();
        
        // Criar imagens
        try
        {
            imagemCenario = Image.createImage("/imagens/cenarioSplash.png");
            imagemTitulo = Image.createImage("/imagens/tituloSplash.png");
            imagemMenus = Image.createImage("/imagens/frasesMenu.png");
        } 
        catch (IOException ioe)
        {
            ioe.printStackTrace();
        }
        catch (NullPointerException npe)
        {
            npe.printStackTrace();
        }
        
        // Criar objetos
        cenario = new Sprite(imagemCenario, 176, 208);
        cenario.setPosition(0, 0);
        
        titulo = new Sprite(imagemTitulo, 126, 92);
        titulo.defineReferencePixel(titulo.getWidth() / 2, titulo.getHeight() / 2);
        titulo.setRefPixelPosition(cenario.getWidth() / 2, 78);
        
        menuPrincipal = new TiledLayer(1, 6, imagemMenus, 99, 16);
        menuJogadores = new TiledLayer(1, 5, imagemMenus, 99, 16);
        menuBluetooth = new TiledLayer(1, 5, imagemMenus, 99, 16);
        
        int posX = (cenario.getWidth() - menuPrincipal.getWidth()) / 2;
        int posY = titulo.getY() + 82;
        
        menuPrincipal.setPosition(posX, posY);
        menuJogadores.setPosition(posX, posY);
        menuBluetooth.setPosition(posX, posY);
                
        camadas.append(titulo);
        camadas.append(menuPrincipal);
        camadas.append(menuJogadores);
        camadas.append(menuBluetooth);
        camadas.append(cenario);
        
        vetorMenuPrincipal = new int[4];
        vetorMenuJogadores = new int[3];
        vetorMenuBluetooth = new int[3];
        vetorMenuAtual = vetorMenuPrincipal;
    }

    /**
     * Inicia a thread de execução do jogo.
     */
    public void start()
    {
        executando = true;
        Thread t = new Thread(this);
        
        // Iniciar menus
        this.inicializarMenus();
        this.atualizarMenus();
        menuPrincipal.setCell(0, 1, this.PLAY_OVER);
        escolhaAtual = vetorMenuAtual[0] + 1;
        t.start();
    }

    public void run()
    {

        this.pincel = getGraphics();
        
        long tempoInicial = 0;
        long tempoFinal = 0;
        int tempoTurnoReal = 0;

        while (executando)
        {
            tempoInicial = System.currentTimeMillis();

            this.escolherMenu(this.getKeyStates());

            renderizar();
            tempoFinal = System.currentTimeMillis();

            tempoTurnoReal = (int) (tempoFinal - tempoInicial);

            if (tempoTurnoReal < TEMPO_TURNO)
            {
                try
                {
                    Thread.sleep(TEMPO_TURNO - tempoTurnoReal);
                }
                catch (InterruptedException ie)
                {
                    ie.printStackTrace();
                }
            }
        }
    }

    private void inicializarMenus()
    { 
        // Menu principal
        vetorMenuPrincipal[0] = this.PLAY_OUT;
        vetorMenuPrincipal[1] = this.INSTRUCTIONS_OUT;
        vetorMenuPrincipal[2] = this.SCORES_OUT;
        vetorMenuPrincipal[3] = this.QUIT_OUT;
        
        // Menu jogadores
        vetorMenuJogadores[0] = this.PLAYER1_OUT;
        vetorMenuJogadores[1] = this.PLAYERS2_OUT;
        vetorMenuJogadores[2] = this.BACK_OUT;
        
        // Menu bluetooth
        vetorMenuBluetooth[0] = this.SEARCH_OUT;
        vetorMenuBluetooth[1] = this.WAIT_OUT;
        vetorMenuBluetooth[2] = this.BACK_OUT;
        
        this.esconderMenus();
        menuPrincipal.setVisible(true);
    }
    
    private void atualizarMenus()
    {
        // Menu principal        
        menuPrincipal.setCell(0, 0, this.MOLDURA_SUPERIOR);
        menuPrincipal.setCell(0, 1, vetorMenuPrincipal[0]);
        menuPrincipal.setCell(0, 2, vetorMenuPrincipal[1]);
        menuPrincipal.setCell(0, 3, vetorMenuPrincipal[2]);
        menuPrincipal.setCell(0, 4, vetorMenuPrincipal[3]);
        menuPrincipal.setCell(0, 5, this.MOLDURA_INFERIOR);
        
        // Menu jogadores        
        menuJogadores.setCell(0, 0, this.MOLDURA_SUPERIOR);
        menuJogadores.setCell(0, 1, vetorMenuJogadores[0]);
        menuJogadores.setCell(0, 2, vetorMenuJogadores[1]);
        menuJogadores.setCell(0, 3, vetorMenuJogadores[2]);
        menuJogadores.setCell(0, 4, this.MOLDURA_INFERIOR);
        
        // Menu bluetooth        
        menuBluetooth.setCell(0, 0, this.MOLDURA_SUPERIOR);
        menuBluetooth.setCell(0, 1, vetorMenuBluetooth[0]);
        menuBluetooth.setCell(0, 2, vetorMenuBluetooth[1]);
        menuBluetooth.setCell(0, 3, vetorMenuBluetooth[2]);
        menuBluetooth.setCell(0, 4, this.MOLDURA_INFERIOR);
    }
    
    private void escolherMenu(int tecla)
    {
        // Capturar teclas
        switch (tecla)
        {
            case GameCanvas.UP_PRESSED:
                if (indiceAtual > 0)
                {
                    // Faz andar o índice do vetor que representa a imagem
                    indiceAtual -= 1;
                    // Torna o número par fazendo aparecer a seta.
                    vetorMenuAtual[indiceAtual] += 1;
                    escolhaAtual = vetorMenuAtual[indiceAtual];
                    // Atualiza os Tyled Layers mostrando as mudanças.
                    this.atualizarMenus();
                    vetorMenuAtual[indiceAtual] -= 1;
                }
                break;
            case GameCanvas.DOWN_PRESSED:
                if (indiceAtual < (vetorMenuAtual.length - 1))
                {
                    indiceAtual += 1;
                    vetorMenuAtual[indiceAtual] += 1;
                    escolhaAtual = vetorMenuAtual[indiceAtual];
                    this.atualizarMenus();
                    vetorMenuAtual[indiceAtual] -= 1;
                }
                break;
            case GameCanvas.RIGHT_PRESSED:
                // # Descobrir qual botão aciona.
                // Fazer a escolha única com base nas variáveis constantes.
                indiceAtual = 0;
                this.atualizarMenus();
                this.clicarMenu(escolhaAtual);
                break;
            default:
                break;
        }
    }
    
    private void clicarMenu(int item)
    {
        // Capturar teclas
        switch (item)
        {
            case PLAYER1_OVER:
                // Single-player  
                this.pinottiMidlet.iniciarSinglePlayer();
                break;
            case PLAYERS2_OVER:
                // 2 Jogadores
                this.esconderMenus();
                menuBluetooth.setCell(0, 1, this.SEARCH_OVER);
                menuBluetooth.setVisible(true);
                vetorMenuAtual = vetorMenuBluetooth;
                break;
            case BACK_OVER:
                // Verificar o menu atual e voltar
                this.esconderMenus();
                if (vetorMenuAtual.equals(vetorMenuJogadores))
                {
                    menuPrincipal.setCell(0, 1, this.PLAY_OVER);
                    menuPrincipal.setVisible(true);
                    vetorMenuAtual = vetorMenuPrincipal;
                }
                else if (vetorMenuAtual.equals(vetorMenuBluetooth))
                {
                    menuJogadores.setCell(0, 1, this.PLAYER1_OVER);
                    menuJogadores.setVisible(true);
                    vetorMenuAtual = vetorMenuJogadores;
                }
                break;
            case INSTRUCTIONS_OVER:
                // Instruções
                break;
            case PLAY_OVER:
                // Jogar
                this.esconderMenus();
                menuJogadores.setCell(0, 1, this.PLAYER1_OVER);
                menuJogadores.setVisible(true);
                vetorMenuAtual = vetorMenuJogadores;
                break;
            case QUIT_OVER:
                // Fechar aplicação
                this.pinottiMidlet.destroyApp(true);
                break;
            case SCORES_OVER:
                // Maiores pontuações
                this.pinottiMidlet.iniciarRecordes();
                break;
            case SEARCH_OVER:
                // Procurar dispositivo (Master)
                this.pinottiMidlet.iniciarMultiMaster();
                break;
            case WAIT_OVER:
                // Aguardar conexão (Slave)
                this.pinottiMidlet.iniciarMultiSlave();
                break;
        }
        escolhaAtual = vetorMenuAtual[0] + 1;
    }
    
    private void esconderMenus()
    {
        menuPrincipal.setVisible(false);
        menuJogadores.setVisible(false);
        menuBluetooth.setVisible(false); 
    }

    private void renderizar()
    {
        // Limpa a tela para evitar manchas de objetos sobrepostos
        pincel.setColor(0xFFFFFF);
        pincel.fillRect(0, 0, pincel.getClipWidth(), pincel.getClipHeight());
        this.camadas.paint(this.pincel, 0, 0);
        flushGraphics();
    }

    public void stop()
    {
        executando = false;
    }
}