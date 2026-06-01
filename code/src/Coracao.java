/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Coracao extends Objeto
{
    // # Verificar posteriormente essas numerações.
    private final int[] sequenciaBrilhar = {0,1,2,3};
    private boolean brilhando;
    private int contaBrilho;
    private final int contaBrilhoInicial = sequenciaBrilhar.length * 3;
    
    public Coracao(Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 15, 18);
        this.setFrameSequence(sequenciaBrilhar);
        this.setRefPixelPosition(0, 0);
    }
    
    public void ativar(Sapo sapo, Caixa caixa)
    {
        sapo.adicionarVida();
        // Posicionar
        this.setRefPixelPosition(caixa.getRefPixelX(), caixa.getRefPixelY());
        // Animar
        contaBrilho = contaBrilhoInicial;
        brilhando = true;
        super.ativar();
    }
    
    private void brilhar()
    {
        if (contaBrilho > 0)
        {
            // Brilhando
            this.nextFrame();
            this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() - 1);
            contaBrilho -= 1;
        }        
        else
        {
            // Fim do ciclo de animação
            brilhando = false;
            super.desativar();
        }
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            if (brilhando)
                brilhar();
        }
    }
    
    public void retornarEstado()
    {}
}