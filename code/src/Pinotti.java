/*
 * PinottiMidlet.java
 *
 * Created on 13 de Setembro de 2007, 09:40
 */

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

/**
 *
 * @author  Blogles
 * @version
 */
public class Pinotti extends MIDlet implements CommandListener{
    
    private Display tela;
    
    private JogoMonoCanvas jogoMonoCanvas;
    private JogoMultiCanvas jogoMultiCanvas;
    private MenuCanvas menuCanvas;
    private RecordesCanvas recordesCanvas;
    
    private Command comandoSelecionar;
    private Command comandoVoltar;
    
    public Pinotti()
    {
        comandoSelecionar = new Command("Select", Command.OK, 1);
        comandoVoltar = new Command("Back", Command.BACK, 0);
    }
    
    public void startApp()
    {        
        tela = Display.getDisplay(this);
        this.iniciarMenu();
    }
    
    public void pauseApp()
    {}
    
    public void destroyApp(boolean unconditional)
    {
        notifyDestroyed();
        System.gc();
    }
    
    protected void iniciarMenu()
    {
        menuCanvas = new MenuCanvas(this);
        menuCanvas.addCommand(this.comandoSelecionar);
        menuCanvas.setCommandListener(this);
        menuCanvas.start();
        tela.setCurrent(menuCanvas);
        
        this.jogoMultiCanvas = null;
        this.jogoMonoCanvas = null;
        this.recordesCanvas = null;
    }
    
    protected void iniciarSinglePlayer()
    {
        // Single-player
        this.jogoMonoCanvas = new JogoMonoCanvas();
        this.jogoMonoCanvas.addCommand(comandoVoltar);
        this.jogoMonoCanvas.setCommandListener(this);
        this.jogoMonoCanvas.start();
        tela.setCurrent(this.jogoMonoCanvas);
    }
    
    protected void iniciarRecordes()
    {
        // Single-player
        this.recordesCanvas = new RecordesCanvas(this);
        this.recordesCanvas.addCommand(comandoVoltar);
        this.recordesCanvas.setCommandListener(this);
        this.recordesCanvas.start();
        tela.setCurrent(this.recordesCanvas);
    }
    
    protected void iniciarMultiMaster()
    {
        this.jogoMultiCanvas = new JogoMultiCanvas(JogoMultiCanvas.MASTER);
        this.jogoMultiCanvas.addCommand(comandoVoltar);
        this.jogoMultiCanvas.setCommandListener(this);
        this.jogoMultiCanvas.start();
        tela.setCurrent(this.jogoMultiCanvas);
    }
    
    protected void iniciarMultiSlave()
    {
        this.jogoMultiCanvas = new JogoMultiCanvas(JogoMultiCanvas.SLAVE);
        this.jogoMultiCanvas.addCommand(comandoVoltar);
        this.jogoMultiCanvas.setCommandListener(this);
        this.jogoMultiCanvas.start();
        tela.setCurrent(this.jogoMultiCanvas);
    }
    
    public void commandAction(Command command, Displayable displayable)
    {
        if (command == comandoSelecionar)
        {
        }
        if (command == comandoVoltar)
        {
            this.iniciarMenu();
        }
    }
}