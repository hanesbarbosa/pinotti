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
public class RecordesCanvas extends GameCanvas implements Runnable
{
    
    private final int FPS = 12;
    private final int TEMPO_TURNO = 1000 / FPS;
    
    private Pinotti pinottiMidlet;
    private boolean executando;
    private Graphics pincel;
    private LayerManager camadas;
    
    private Image imagemCenario, imagemTitulo, imagemMenus, imagemAlgarismos;
    private Sprite cenario, titulo;
    private TiledLayer placarRecordes;
    private PlacarPontos recorde1, recorde2, recorde3, recorde4, recorde5;
    private BancoRecordes bancoRecordes;

    /** Creates a new instance of JogoCanvas */
    public RecordesCanvas(Pinotti pinottiMidlet)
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
            imagemAlgarismos = Image.createImage("/imagens/algarismos.png");
        } 
        catch (IOException ioe)
        {
            ioe.printStackTrace();
        }
        catch (NullPointerException npe)
        {
            npe.printStackTrace();
        }
        
        // Criar objeto Cenário
        cenario = new Sprite(imagemCenario, 176, 208);
        cenario.setPosition(0, 0);
        
        // Criar objeto Título
        titulo = new Sprite(imagemTitulo, 126, 92);
        
        // Criar objeto ao fundo dos pontos
        placarRecordes = new TiledLayer(1, 8, imagemMenus, 99, 16);
        placarRecordes.setCell(0, 0, 1);
        placarRecordes.setCell(0, 1, 15);
        placarRecordes.setCell(0, 2, 21);
        placarRecordes.setCell(0, 3, 21);
        placarRecordes.setCell(0, 4, 21);
        placarRecordes.setCell(0, 5, 21);
        placarRecordes.setCell(0, 6, 21);
        placarRecordes.setCell(0, 7, 2);
        
        // Criar objetos das pontuações
        recorde1 = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.NENHUMA, null);
        recorde2 = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.NENHUMA, null);
        recorde3 = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.NENHUMA, null);
        recorde4 = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.NENHUMA, null);
        recorde5 = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.NENHUMA, null);
        
        // Posicionar objetos
        // Para mudar a posição do conjunto é só mudar a posição do título
        titulo.defineReferencePixel(titulo.getWidth() / 2, titulo.getHeight() / 2);
        titulo.setRefPixelPosition(cenario.getWidth() / 2, 40);
        
        int posX = (cenario.getWidth() - placarRecordes.getWidth()) / 2;
        int posY = titulo.getY() + 82;
        
        placarRecordes.setPosition(posX, posY);
        
        posX = placarRecordes.getX() + ((placarRecordes.getWidth() - recorde1.getWidth()) / 2) + 3;
        posY = placarRecordes.getY() + 40;
        int espacoY = 2;
        
        recorde1.setPosition(posX, posY);
        posY = recorde1.getY() + recorde1.getHeight() + espacoY;
        recorde2.setPosition(posX, posY);
        posY = recorde2.getY() + recorde2.getHeight() + espacoY;
        recorde3.setPosition(posX, posY);
        posY = recorde3.getY() + recorde3.getHeight() + espacoY;
        recorde4.setPosition(posX, posY);
        posY = recorde4.getY() + recorde4.getHeight() + espacoY;
        recorde5.setPosition(posX, posY);
                
        // Recuperar pontuações
        this.bancoRecordes = new BancoRecordes();
        int[] recordes = this.bancoRecordes.recuperarRecordes();
        
        recorde1.atribuirPontos("" + recordes[0]);
        recorde2.atribuirPontos("" + recordes[1]);
        recorde3.atribuirPontos("" + recordes[2]);
        recorde4.atribuirPontos("" + recordes[3]);
        recorde5.atribuirPontos("" + recordes[4]);
        
        // Adicionar pontuações
        camadas.append(titulo);
        camadas.append(recorde1);
        camadas.append(recorde2);
        camadas.append(recorde3);
        camadas.append(recorde4);
        camadas.append(recorde5);
        camadas.append(placarRecordes);
        camadas.append(cenario);
    }

    /**
     * Inicia a thread de execução do jogo.
     */
    public void start()
    {
        executando = true;
        Thread t = new Thread(this);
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

    /**
     * Coordena a renderização da tela.
     * @param g Objeto gráfico onde será renderizado o buffer da GameCanvas
     */
    private void renderizar()
    {
        // Limpa a tela para evitar manchas de objetos sobrepostos
        pincel.setColor(0xFFFFFF);
        pincel.fillRect(0, 0, pincel.getClipWidth(), pincel.getClipHeight());
        this.camadas.paint(this.pincel, 0, 0);
        flushGraphics();
    }

    /**
     * Sinaliza a última execução do ciclo principal do jogo.
     */
    public void stop()
    {
        executando = false;
    }
}
