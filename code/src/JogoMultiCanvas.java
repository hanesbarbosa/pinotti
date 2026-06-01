/*
 * JogoCanvas.java
 *
 * Created on 13 de Setembro de 2007, 16:37
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

import javax.microedition.lcdui.*;

/**
 *
 * @author Blogles
 */
public class JogoMultiCanvas extends BluetoothCanvas implements Runnable
{

    private final int FPS = 12;
    private final int TEMPO_TURNO = 1000 / FPS;
    private boolean executando;
    private Graphics pincel;
    protected Cerebro cerebro;    

    /** Creates a new instance of JogoCanvas */
    public JogoMultiCanvas(int tipo)
    {
        // Cria o GameCanvas
        super(tipo);

        if (super.tipo == MASTER)
            cerebro = new Cerebro(this, Cerebro.MASTER);
        else
            cerebro = new Cerebro(this, Cerebro.SLAVE);
        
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
        cerebro.ativarObjetos();
        
        long tempoInicial = 0;
        long tempoFinal = 0;
        int tempoTurnoReal = 0;
        
        // Executar procedimentos para a conexão.
        if (this.tipo == BluetoothCanvas.MASTER)
            super.master();
        else
            super.slave();
        
        // Turno de jogo.
        while (executando) {

            tempoInicial = System.currentTimeMillis();                    
            // Enviar e receber teclas.
            if (this.tipo == BluetoothCanvas.MASTER)
            {
                // Master
                int tecla = this.getKeyStates();
                this.cerebro.capturarTeclaMaster(tecla);
                super.enviar("" + tecla);
                this.cerebro.capturarTeclaSlave(Integer.parseInt(super.receber()));
            }
            else
            {
                // Slave
                int tecla = this.getKeyStates();
                this.cerebro.capturarTeclaSlave(tecla);
                super.enviar("" + tecla);
                this.cerebro.capturarTeclaMaster(Integer.parseInt(super.receber()));
            }
            
            // Atualizar estados dos objetos.
            this.cerebro.atualizarEstados();
            
            // Pintar a tela.
            renderizar();
            
            // Calcular tempo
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
