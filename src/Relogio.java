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
public class Relogio extends TiledLayer
{

    private final int algarismos = 2;
    private int tempo = 50;
    private int FPS;
    private int contaCiclo;
    private boolean ativo;
    private boolean contando;
    private Cerebro cerebro;
    
    // # Passar posicionamento
    public Relogio(Image imagem, Cerebro cerebro, int FPS)
    {
        super(2, 1, imagem, 12, 12); 
        this.cerebro = cerebro;
        this.FPS = FPS;
    }
    
    protected void ativar()
    {
        // Posicionar
        int posX = (this.cerebro.cenario.getWidth() / 2) - (this.getWidth() / 2);
        int posY = this.cerebro.cenario.getY() + 5;
        this.setPosition(posX, posY);
        this.atribuirTempo("" + this.tempo);
        this.contaCiclo = this.FPS;
        this.contando = true;
        this.ativo = true;
    }
    
    protected void desativar()
    {
        this.contando = false;
        this.ativo = false;
        this.setVisible(false);
    }
    
    protected void diminuirTempo()
    {
        // Se já se passou um segundo
        if (this.contaCiclo > 0)
        {
            this.contaCiclo--;
        }
        else
        {
            if (this.tempo > 0)
            {
                this.tempo -= 1;
                this.atribuirTempo("" + tempo);
            }
            else
            {
                // # game over
                this.cerebro.finalizarJogo();
            }
            this.contaCiclo = this.FPS;
        }
    }
    
    protected void atribuirTempo(String segundos)
    {
        char[] caracteres = segundos.toCharArray();
        int colunas = this.getColumns();
        
        // Zerar tudo antes de atribuir novo valor
        zerarRelogio();
        
        if (caracteres.length <= colunas)
        {
            for (int i = caracteres.length - 1; i >= 0; i--)
            {
                this.setCell(colunas - 1, 0, Character.digit(caracteres[i], 10) + 1);
                colunas--;
            }
        }
    }
    
    protected void zerarRelogio()
    {
        for (int i = 0; i < algarismos; i++)
            this.setCell(i, 0, 1);
    }
    
    public void atualizarEstado()
    {
        if (ativo)
        {
            if (contando)
                this.diminuirTempo();
        }
    }
}
