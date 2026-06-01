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
public class Letreiro extends TiledLayer
{
    private boolean ativo;
    private Cerebro cerebro;
    private char[] letras;
    private final int PAR = 0;
    private final int IMPAR = 1;
    private int exposicao;
    public static final int FINITO = 2;
    public static final int INFINITO = 3;
    private boolean aparecendo;
    private final int tempoAparicao = 20;
    private int contaTempo = 0;
    
    public Letreiro(Image imagem, Cerebro cerebro)
    {
        super(25, 1, imagem, 7, 12);
        this.cerebro = cerebro;
        
        this.posicionar(PAR);
        this.ativo = false;
    }
    
    protected void ativar(String texto, int tempo)
    {
        // Tempo de aparição
        this.exposicao = tempo;
        // Se cabe na tela
        if (texto.length() > this.getColumns())
            texto = texto.substring(0, this.getColumns());
        // Preencher letreiro
        this.preencher(texto);
        // Posicionar
        this.posicionar((texto.length() % 2) == 0 ? PAR : IMPAR);
        // Restaurar tempo
        this.contaTempo = this.tempoAparicao;
        // Tornar visível
        this.setVisible(true);
        // Manter visível por um tempo
        this.aparecendo = true;
        this.ativo = true;
    }
    
    protected void desativar()
    {
        this.setVisible(false);
        this.ativo = false;
        this.aparecendo = false;
    }
    
    private void preencher(String texto)
    {        
        this.letras = texto.toUpperCase().toCharArray();
        
        int indiceInicial = (int)((this.getColumns() - this.letras.length) / 2);
        // Limpar antes de atribuir
        for (int i = 0; i < this.getColumns(); i++)
            this.setCell(i, 0, 0);
        
        for (int i = 0; i < letras.length; i++)
        {
            this.setCell(indiceInicial, 0, indiceImagem(letras[i]));
            indiceInicial += 1;
        }
    }
    
    private int indiceImagem(char letra)
    {
        int indice = 0;
        switch (letra)
        {
            case '0':
                indice = 1;
                break;
            case '1':
                indice = 2;
                break;
            case '2':
                indice = 3;
                break;
            case '3':
                indice = 4;
                break;
            case '4':
                indice = 5;
                break;
            case '5':
                indice = 6;
                break;
            case '6':
                indice = 7;
                break;
            case '7':
                indice = 8;
                break;
            case '8':
                indice = 9;
                break;
            case '9':
                indice = 10;
                break;
            case 'A':
                indice = 11;
                break;
            case 'B':
                indice = 12;
                break;
            case 'C':
                indice = 13;
                break;
            case 'D':
                indice = 14;
                break;
            case 'E':
                indice = 15;
                break;
            case 'F':
                indice = 16;
                break;
            case 'G':
                indice = 17;
                break;
            case 'H':
                indice = 18;
                break;
            case 'I':
                indice = 19;
                break;
            case 'J':
                indice = 20;
                break;
            case 'K':
                indice = 21;
                break;
            case 'L':
                indice = 22;
                break;
            case 'M':
                indice = 23;
                break;
            case 'N':
                indice = 24;
                break;
            case 'O':
                indice = 25;
                break;
            case 'P':
                indice = 26;
                break;
            case 'Q':
                indice = 27;
                break;
            case 'R':
                indice = 28;
                break;
            case 'S':
                indice = 29;
                break;
            case 'T':
                indice = 30;
                break;
            case 'U':
                indice = 31;
                break;
            case 'V':
                indice = 32;
                break;
            case 'X':
                indice = 33;
                break;
            case 'W':
                indice = 34;
                break;
            case 'Y':
                indice = 35;
                break;
            case 'Z':
                indice = 36;
                break;
            case '.':
                indice = 37;
                break;
            case '?':
                indice = 38;
                break;
            case '!':
                indice = 39;
                break;
            case ' ':
                indice = 40;
                break;
            default:
                indice = 38;
                break;
        }
        return indice;
    }
    
    private void aparecer()
    {
        if (this.contaTempo > 0)
        {
            this.contaTempo--;
        }
        else
        {
            this.desativar();
        }
    }
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            //contar tempo para apagar
            if (this.exposicao == FINITO)
            {
                if (this.aparecendo)
                this.aparecer();
            }
        }
    }
    
    private void posicionar(int mod)
    {
        int posX = 0;
        int posY = 0;
        
        if (mod == PAR)
        {
            // Afasta um pouco para a direita para centralizar
            // (meia letra do alfabeto a mais)
            posX = ((this.cerebro.cenario.getWidth() - this.getWidth()) / 2) + (this.getCellWidth() / 2);
        }
        else
        {
            posX = (this.cerebro.cenario.getWidth() - this.getWidth()) / 2;
        }
        posY = this.cerebro.cenario.getY() + 70;        
        this.setPosition(posX, posY);
    }
}
