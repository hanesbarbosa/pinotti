/*
 * JogoCanvas.java
 *
 * Created on 13 de Setembro de 2007, 16:37
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;

/**
 *
 * @author Blogles
 */
public class JogoMonoCanvas extends GameCanvas implements Runnable
{

    private final int FPS = 12;
    private final int TEMPO_TURNO = 1000 / FPS;
    private boolean executando;
    private Graphics pincel;
    protected Cerebro cerebro;

    /** Creates a new instance of JogoCanvas */
    public JogoMonoCanvas() 
    {
        // Cria o GameCanvas
        super(true);
        cerebro = new Cerebro(this, Cerebro.MONO);
        cerebro.criarJogo();
    }

    public void start() 
    {
        executando = true;
        Thread t = new Thread(this);
        t.start();
    }

    public void run() 
    {

        this.pincel = getGraphics();
        this.cerebro.ativarObjetos();
        long tempoInicial = 0;
        long tempoFinal = 0;
        int tempoTurnoReal = 0;

        while (executando) {
            tempoInicial = System.currentTimeMillis();

            // Cérebro atualiza estados
            this.cerebro.capturarTecla(this.getKeyStates());
            this.cerebro.atualizarEstados();

            renderizar();
            tempoFinal = System.currentTimeMillis();

            tempoTurnoReal = (int) (tempoFinal - tempoInicial);

            if (tempoTurnoReal < TEMPO_TURNO) {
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

    private void renderizar() 
    {
        // Limpa a tela para evitar manchas de objetos sobrepostos
        pincel.setColor(0xFFFFFF);
        pincel.fillRect(0, 0, pincel.getClipWidth(), pincel.getClipHeight());
        this.cerebro.retornarCamadas().paint(pincel, 0, 0);
        flushGraphics();
    }
    
    protected int framesPorSegundo()
    {
        return this.FPS;
    }

    public void stop()
    {
        executando = false;
    }
}
