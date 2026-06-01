/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Fogo extends Objeto
{    
    private final int[] sequenciaAnimacao = {0,1,2,3,4};
    private final int ciclosFogo = sequenciaAnimacao.length * 2;
    private boolean queimando;
    private int contaFogo;
    
    public Fogo(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 24, 36);
        this.setFrameSequence(sequenciaAnimacao);
    }
    
    public void ativar(Caixa caixa)
    {
        this.setRefPixelPosition(caixa.getRefPixelX(), caixa.getRefPixelY());
        queimando = true;
        contaFogo = ciclosFogo;
        super.ativar();
    }
    
    private void queimar()
    {
        if (contaFogo > 0)
        {
            this.nextFrame();
            contaFogo -= 1;
        }
        else
        {
            // Apagar
            queimando = false;
            super.desativar();
        }
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            if (queimando)
                queimar();
            for (int i = 0; i < this.cerebro.sapos.length; i++)
            {
                if (!this.cerebro.sapos[i].estaMorrendo() && this.colidiu(this.cerebro.sapos[i]))
                {
                    this.cerebro.sapos[i].causarDano();
                }
            }
        }
    }
    
    public void retornarEstado()
    {}
}
