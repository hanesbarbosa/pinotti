/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Mina extends Objeto
{
    private boolean armando, piscando, explodindo;
    
    private final int[] sequenciaArmar = {0,0,0,0,1,1,1,1};
    private final int[] sequenciaPiscar = {2,3};
    private final int[] sequenciaExplodir = {4,5,6,7,8,9};
    
    public Mina(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 45, 33);
        this.desativar();
    }
    
    public void ativar(Sapo sapo)
    {
        if (sapo.viradoDireita())
        {
            this.setRefPixelPosition(sapo.getRefPixelX() + 30, this.cerebro.cenario.getRefPixelY() + 144);
        }
        else
        {
            this.setRefPixelPosition(sapo.getRefPixelX() - 30, this.cerebro.cenario.getRefPixelY() + 144);
        }
        
        this.setFrameSequence(sequenciaArmar);
        this.armando = true;
        this.piscando = false;
        this.explodindo = false;
        super.ativar();
    }     
    
    private void armar()
    {
        // Se terminou de armar
        if (this.getFrame() == (this.sequenciaArmar.length - 1))
        {
            this.setFrameSequence(this.sequenciaPiscar);
            this.armando = false;
            this.piscando = true;
            this.explodindo = false;
        }
        else
        {
            // Ainda armando
            this.nextFrame();
        }
    }
    
    private void piscar()
    {
        this.nextFrame();
        // # Detectar colisão.
        for (int i = 0; i < this.cerebro.sapos.length; i++)
        {
            if (this.colidiu(this.cerebro.sapos[i]))
            {
                this.setFrameSequence(this.sequenciaExplodir);
                this.piscando = false;
                this.explodindo = true;
            }
        }
    }
    
    private void explodir()
    {
        // Se terminou de explodir
        if (this.getFrame() == (this.sequenciaExplodir.length - 1))
        {
            this.setFrameSequence(this.sequenciaArmar);
            this.armando = false;
            this.piscando = false;
            this.explodindo = false;
            super.desativar();
        }
        else
        {
            // Ainda explodindo
            this.nextFrame();
            for (int i = 0; i < this.cerebro.sapos.length; i++)
            {
                if (!this.cerebro.sapos[i].estaMorrendo() && this.colidiu(this.cerebro.sapos[i]))
                {
                    this.cerebro.sapos[i].causarDano();
                    this.cerebro.sapos[i].zerarPontos();
                }
            }
        }
    }

    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            // Armar
            if (this.armando)
                armar();
            // Piscar
            if (this.piscando)
                piscar();
            // Explodir
            if (this.explodindo)
                explodir();
        }
    }
    
    public void retornarEstado()
    {}
}
