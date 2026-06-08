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
public class PlacarPontos extends TiledLayer
{
    private int algarismos;
    protected int numeroPontos;
    public boolean ativo;
    private int posicao;
    public static final int ESQUERDA = 0;
    public static final int DIREITA = 1;
    public static final int NENHUMA = 2;
    private boolean bateuRecorde;
    private Cerebro cerebro;
    
    // # Passar posicionamento
    public PlacarPontos(Image imagem, int algarismos, int posicao, Cerebro cerebro)
    {
        super(algarismos, 1, imagem, 12, 12); 
        this.algarismos = algarismos;
        this.posicao = posicao;
        this.cerebro = cerebro;
        // Preencher inicialmente o placar
        zerarPlacar();
    }
    
    protected void ativar()
    {
        int posX = 0;
        int posY = 0;
        // Posicionar
        if (posicao == DIREITA)
        {
            posX = this.cerebro.cenario.getWidth() - (this.getWidth() + 5);
            posY = this.cerebro.cenario.getY() + 5;
            this.setPosition(posX, posY);
        }
        else if (posicao == ESQUERDA)
        {
            posX = this.cerebro.cenario.getX() + 5;
            posY = this.cerebro.cenario.getY() + 5;
            this.setPosition(posX, posY);
        }
        this.cerebro.letreiro.ativar("go!", Letreiro.FINITO);
        this.ativo = true;
    }
    
    protected void adicionarPontos(int pontos)
    {
        numeroPontos += pontos;
        atribuirPontos("" + numeroPontos);
        
        if (pontos > 255)
            this.cerebro.letreiro.ativar("Good score!", Letreiro.FINITO);
        
        if (!bateuRecorde && this.cerebro.bancoRecordes != null)
        {
            if (this.cerebro.bancoRecordes.novoRecorde(pontos))
            {
                this.cerebro.letreiro.ativar("New record!", Letreiro.FINITO);
                this.bateuRecorde = true;
            }
        }
    }
    
    protected void subtrairPontos(int pontos)
    {
        int resultado = numeroPontos - pontos;
        if (resultado >= 0)
            numeroPontos = resultado;
        else
            numeroPontos = 0;
        atribuirPontos("" + numeroPontos);
    }
    
    protected void atribuirPontos(String pontos)
    {
        char[] caracteres = pontos.toCharArray();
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
        for (int i = 0; i < algarismos; i++)
            this.setCell(i, 0, 1);
    }
    
    protected int recuperarPontos()
    {
        return this.numeroPontos;
    }
}
