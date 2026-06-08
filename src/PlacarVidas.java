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
public class PlacarVidas extends TiledLayer
{
    protected int numeroVidas;
    protected boolean ativo;
    private int posicao;
    public static final int ESQUERDA = 0;
    public static final int DIREITA = 1;
    private Cerebro cerebro;
    
    public PlacarVidas(Image imagem, int numeroVidas, int posicao, Cerebro cerebro)
    {
        super(numeroVidas, 1, imagem, 15, 15);
        this.numeroVidas = numeroVidas;
        this.posicao = posicao;
        this.cerebro = cerebro;
        this.encherVidas();
    }
    
    protected void ativar()
    {
        int posX = 0;
        int posY = 0;
        // Posicionar
        if (posicao == DIREITA)
        {
            posX = this.cerebro.cenario.getWidth() - (this.getWidth() + 5);
            posY = this.cerebro.cenario.getY() + 20;
            this.setPosition(posX, posY);
        }
        else if (posicao == ESQUERDA)
        {
            posX = this.cerebro.cenario.getX() + 5;
            posY = this.cerebro.cenario.getY() + 20;
            this.setPosition(posX, posY);
        }
         
        this.ativo = true;
    }
    
    protected void adicionarVida()
    {
        if (numeroVidas < this.getColumns())
        {
            numeroVidas += 1;
            atribuirVidas();
        }
    }
    
    protected void subtrairVida()
    {
        if (numeroVidas > 0)
        {
            if (numeroVidas == 1)
                this.cerebro.letreiro.ativar("be carefull", Letreiro.FINITO);
            numeroVidas -= 1;
            atribuirVidas();
        }
        else
        {
            // Procedimentos de game over
            this.cerebro.finalizarJogo();
        }
    }
    
    private void atribuirVidas()
    {
        int numeroCoracoes = numeroVidas;
        // Zerar tudo antes de atribuir novo valor
        esvaziarVidas();
        
        for (int i = this.getColumns(); i > 0; i--)
        {
            if (numeroCoracoes <= 0)
                break;
            this.setCell(i - 1, 0, 1);
            numeroCoracoes -= 1;
        }
    }
    
    private void encherVidas()
    {
        for (int i = 0; i < this.getColumns(); i++)
            this.setCell(i, 0, 1);
    }
    
    private void esvaziarVidas()
    {
        for (int i = 0; i < this.getColumns(); i++)
            this.setCell(i, 0, 2);
    }
}
