/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Peixe extends Objeto
{
    private boolean pulando, subindo, descendo;
    private final int[] sequenciaPular = {0, 1, 2, 1};
    private final int[] passosYPulo = {50, 30, 10, 5, 3, 2, 1};
    private int contaPulo = 0;
    
    public Peixe(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 24, 35);
        this.setFrameSequence(sequenciaPular);
        this.setRefPixelPosition(0, 0);
    }
    
    public void ativar(Caixa caixa)
    {
        // Posicionar em baixo do cenário
        this.setRefPixelPosition(caixa.getRefPixelX(), this.cerebro.cenario.getHeight() + this.getHeight());
        // Animar
        subindo = true;
        pulando = true;
        super.ativar();
    }
    
    private void pular()
    {
        if (subindo)
        {
            if (contaPulo <= (passosYPulo.length - 1))
            {
                this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() - passosYPulo[contaPulo]);
                contaPulo += 1;
            }
            else
            {
                subindo = false;
                descendo = true;
            }
        }
        else if (descendo)
        {
            if (contaPulo > 0)
            {
                contaPulo -= 1;
                this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() + passosYPulo[contaPulo]);
            }
            else
            {
                subindo = true;
                descendo = false;
                pulando = false;
                super.desativar();
            }
        }
        nextFrame();
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            if (pulando)
                pular();
            for (int i = 0; i < this.cerebro.sapos.length; i++)
            {
                if (!this.cerebro.sapos[i].estaMorrendo() && this.colidiu(this.cerebro.sapos[i]))
                    this.cerebro.sapos[i].causarDano();
            }
        }
    }
    
    public void retornarEstado()
    {}
}
