/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Raio extends Objeto
{
    private final int[] sequenciaAnimacao = {0,1,2};
    
    public Raio(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 31, 82);
        this.setFrameSequence(sequenciaAnimacao);
        this.defineReferencePixel(20, -8);
    }
    
    public void ativar()
    {
        super.ativar();
    }
    
    private void mover()
    {
        this.setRefPixelPosition(this.cerebro.nuvem.getRefPixelX(), this.cerebro.nuvem.getRefPixelY());
        for (int i = 0; i < this.cerebro.sapos.length; i++)
        {
            if (!this.cerebro.sapos[i].estaMorrendo() && this.colidiu(this.cerebro.sapos[i]))
                this.cerebro.sapos[i].causarDano();
        }
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            this.mover();
            this.nextFrame();
        }
    }
    
    public void retornarEstado()
    {}
}
