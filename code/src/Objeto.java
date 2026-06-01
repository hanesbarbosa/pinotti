/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
/**
 *
 * @author Blogles
 */
public abstract class Objeto extends Sprite
{
    protected int passoX;
    protected int passoY;
    protected boolean ativo = false;
    protected Cerebro cerebro;
    
    public Objeto(Image imagem, Cerebro cerebro, int largura, int altura)
    {
        super(imagem, largura, altura);
        this.cerebro = cerebro;
        this.defineReferencePixel(this.getWidth() / 2, this.getHeight() / 2);
        this.desativar();
    }

    public void ativar()
    {
        this.ativo = true;
        this.setVisible(true);
    }
    
    public void desativar()
    {
        this.ativo = false;
        this.setVisible(false);
    }
    
    public abstract void atribuirEstado();
    public abstract void atualizarEstado();
    public abstract void retornarEstado();
    
    protected boolean colidiu(Objeto objeto)
    {
        return this.collidesWith(objeto, true);
    }
}