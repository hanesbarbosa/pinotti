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
public class Cenario extends Sprite{

    public final int alturaPonte = 142;
    public final int alturaAbismo = this.getHeight();
    public final int limiteEsquerdo = this.getX();
    public final int limiteDireito = this.getX() + this.getWidth();
    
    public Cenario(Image imagem) {
        super(imagem);
        this.setPosition(0, 0);
    }
}
