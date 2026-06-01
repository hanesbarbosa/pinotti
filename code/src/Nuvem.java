/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Nuvem extends Objeto
{
    private final int[] sequenciaVoar = {0, 1, 2};
    private int altura;
    private boolean voando, subindo, voarDireita;
    private Sapo sapo;
    
    public Nuvem(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 38, 27);
        this.cerebro = cerebro;
        this.passoY = 4;
        this.passoX = 6;
        this.setFrameSequence(sequenciaVoar);
        this.setRefPixelPosition(0, 0);
    }
    
    public void ativar(Sapo sapo, Caixa caixa)
    {
        this.sapo = sapo;
        this.setRefPixelPosition(caixa.getRefPixelX(), caixa.getRefPixelY());
        altura = this.cerebro.cenario.getX() + 75;
        subindo = true;
        super.ativar();
    }
    
    public void desaparecer()
    {
        voando = false;
        this.cerebro.raio.desativar();
        super.desativar();
    }
    
    private void voar()
    {
        // # Voar atrás do sapo
        if (voarDireita)
        {
            this.setRefPixelPosition(this.getRefPixelX() + this.passoX, this.getRefPixelY());
            if ((this.getRefPixelX() - (this.getWidth() / 2)) > this.cerebro.cenario.limiteDireito)
                desaparecer();
        }
        else
        {
            this.setRefPixelPosition(this.getRefPixelX() - this.passoX, this.getRefPixelY());
            if ((this.getRefPixelX() + (this.getWidth() / 2)) < this.cerebro.cenario.limiteEsquerdo)
                desaparecer();
        }
    }
    
    private void subir()
    {
        // Subir até altura correta
        if (this.getRefPixelY() > altura)
        {
            this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() - this.passoY);
        }
        else
        {
            if (this.sapo.getRefPixelX() > this.getRefPixelX())
                voarDireita = true;
            else
                voarDireita = false;
            subindo = false;
            voando = true;
            this.cerebro.raio.ativar();
        }
    }
    
    protected void posicionar(int posX, int posY)
    {
        this.setRefPixelPosition(posX, posY);
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            if (subindo)
                subir();
            if (voando)
                voar();
            this.nextFrame();
        }
    }
    
    public void retornarEstado()
    {}
}
