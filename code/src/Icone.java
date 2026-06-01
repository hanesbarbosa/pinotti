/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
/**
 *
 * @author hanes
 */
public class Icone extends Objeto
{
    private final int[] sequenciaNormal = {0,1};
    public static final int ESQUERDA = 0;
    public static final int DIREITA = 1;
    
    public Icone(Image imagem, int largura, int altura, Cerebro cerebro)
    {
        super(imagem, cerebro, largura, altura);
        this.setFrameSequence(sequenciaNormal);
    }
    
    public void ativar(Layer placar, int posicao)
    {
        if (posicao == Icone.DIREITA)
        {
            this.setFrame(1);
            this.defineReferencePixel(this.getX(), this.getHeight() / 2);
            this.setRefPixelPosition((placar.getX() + placar.getWidth()) - 2, placar.getY() + (placar.getHeight() / 2));
        }
        else
        {
            this.setFrame(0);
            this.defineReferencePixel(this.getWidth(), this.getHeight() / 2);
            this.setRefPixelPosition(placar.getX() + 2, placar.getY() + (placar.getHeight() / 2));
        }
        super.ativar();
    }
    
    public void atribuirEstado() 
    {}
    
    public void atualizarEstado() 
    {}
    
    public void retornarEstado() 
    {}
}