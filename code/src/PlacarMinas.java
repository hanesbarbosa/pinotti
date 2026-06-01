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
public class PlacarMinas extends TiledLayer
{
    private int numeroMinas;
    public boolean ativo;
    private int posicao;
    public static final int ESQUERDA = 0;
    public static final int DIREITA = 1;
    private Cerebro cerebro;
    
    // # Passar posicionamento
    public PlacarMinas(Image imagem, int posicao, Cerebro cerebro)
    {
        super(2, 1, imagem, 12, 12); 
        this.posicao = posicao;
        this.cerebro = cerebro;
        zerarPlacar();
    }
    
    protected void ativar()
    {
        int posX = 0;
        int posY = 0;
        // Posicionar
        if (posicao == DIREITA)
        {
            posX = this.cerebro.cenario.getWidth() - (this.getWidth() + 28);
            posY = this.cerebro.cenario.getY() + 38;
            this.setPosition(posX, posY);
        }
        else if (posicao == ESQUERDA)
        {
            posX = this.cerebro.cenario.getX() + 28;
            posY = this.cerebro.cenario.getY() + 38;
            this.setPosition(posX, posY);
        }
        
        this.ativo = true;
    }
    
    protected void adicionarMina()
    {
        numeroMinas += 1;
        atribuirMina("" + numeroMinas);
    }
    
    protected void subtrairMina(Sapo sapo)
    {
        if (numeroMinas > 0)
        {
            for (int i = 0; i < this.cerebro.minas.length; i++)
            {
                if (!this.cerebro.minas[i].ativo)
                {
                    this.cerebro.minas[i].ativar(sapo);
                    numeroMinas -= 1;
                    break;
                }
            }
            atribuirMina("" + numeroMinas);
        }
    }
    
    protected void atribuirMina(String numeroMinas)
    {
        char[] caracteres = numeroMinas.toCharArray();
        int colunas = this.getColumns();
        
        // Zerar tudo antes de atribuir novo valor
        zerarPlacar();
        
        if (caracteres.length <= colunas)
        {
            for (int i = caracteres.length - 1; i >= 0; i--)
            {
                this.setCell(colunas - 1, 0, Character.digit(caracteres[i], 10) + 1);
                colunas--;
            }
        }
    }
    
    protected void zerarPlacar()
    {
        for (int i = 0; i < this.getColumns(); i++)
            this.setCell(i, 0, 1);
    }
}