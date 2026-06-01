/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
import java.util.*;
/**
 *
 * @author Blogles
 */
public class Caixa extends Objeto
{
    private int tipo;
    private Random sorteio;
    private int tempo, tempoInicial;
    private boolean aguardando, caindo, quebrando;
    private int framePrincipal;
    private final int[] sequenciaNormal = {0,1,2,3,4,5,6,7,8,9};
    private final int[] sequenciaQuebrar = {0,6,7,8,9};
    
    public static final int CAIXA_MOSQUITO = 0;
    public static final int CAIXA_CORACAO = 1;
    public static final int CAIXA_FOGO = 2;
    public static final int CAIXA_PEIXE = 3;
    public static final int CAIXA_NUVEM = 4;
    public static final int CAIXA_MINA = 5;
    
    public Caixa(int tipo, Image imagem, Cerebro cerebro)
    {
        super(imagem, cerebro, 26, 25);
        this.tipo = tipo;
        // Tipo de caixa
        switch (this.tipo)
        {
            case CAIXA_MOSQUITO:
                this.framePrincipal = 0;
                this.tempoInicial = 2;
                break;
            case CAIXA_CORACAO:
                this.framePrincipal = 1;
                this.tempoInicial = 20;
                break;
            case CAIXA_FOGO:
                this.framePrincipal = 2;
                this.tempoInicial = 5;
                break;
            case CAIXA_PEIXE:
                this.framePrincipal = 3;
                this.tempoInicial = 10;
                break;
            case CAIXA_NUVEM:
                this.framePrincipal = 4;
                this.tempoInicial = 25;
                break;
            case CAIXA_MINA:
                this.framePrincipal = 5;
                this.tempoInicial = 7;
                break;
            default:
                this.framePrincipal = 0;
                this.tempoInicial = 5;
        }
        
        tempo = tempoInicial;
        this.setFrame(this.framePrincipal);
        // Passada do movimento (pixels)
        this.passoY = 4;
        
        this.aguardando = true;
    }
    
    public void ativar()
    {
        // # posicionar
        posicionar();
        this.ativo = true;
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstado()
    {
        if (this.ativo) {
            // Aguardar
            if (this.aguardando)
            {
                this.aguardar();
            } 
            // Cair
            if (this.caindo)
            {
                this.cair();
            }
            // quebrar
            if (this.quebrando)
            {
                this.quebrar();
            } 
        }
    }
    
    public void retornarEstado()
    {}
    
    private void aguardar() {
        if (this.tempo > 0)
        {
            this.tempo--;
        }
        else
        {
            this.setVisible(true);
            this.aguardando = false;
            this.caindo = true;
            this.posicionar();
        }
    }
    
    private void cair()
    {
        // Aumentar y
        this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() + this.passoY);
        
        // Se chegou ao fim do cenário
        if (this.getY() > this.cerebro.cenario.alturaAbismo)
        {
            this.colidir();
        }
        else
        {
            // Verificar colisão para cada sapo
            for (int i = 0; i < this.cerebro.sapos.length; i++)
            {
                if (!this.cerebro.sapos[i].estaMorrendo() && this.colidiu(this.cerebro.sapos[i]))
                {
                    // Verificar o tipo da caixa para acionar os respectivos objetos
                    switch (this.tipo)
                    {
                        case CAIXA_MOSQUITO:
                            this.cerebro.pontuacao.ativar(this.cerebro.sapos[i], this);
                            break;
                        case CAIXA_CORACAO:
                            this.cerebro.coracao.ativar(this.cerebro.sapos[i], this);
                            break;
                        case CAIXA_FOGO:
                            this.cerebro.fogo.ativar(this);
                            break;
                        case CAIXA_PEIXE:
                            this.cerebro.peixe.ativar(this);
                            break;
                        case CAIXA_NUVEM:
                            this.cerebro.nuvem.ativar(this.cerebro.sapos[i], this);
                            break;
                        case CAIXA_MINA:
                            this.cerebro.sapos[i].adicionarMina();
                            break;
                    }

                    colidir();
                }
            }
        }
    }
    
    private void colidir()
    {
        this.setFrameSequence(sequenciaQuebrar);
        this.caindo = false;
        this.quebrando = true;
    }
    
    private void quebrar()
    {
        // Quebrando
        if (this.getFrame() == (this.sequenciaQuebrar.length - 1))
        {
            
            // Restaurar a imagem inicial
            this.setFrameSequence(sequenciaNormal);
            this.setFrame(framePrincipal);
            
            // Restaurar o tempo de espera
            this.tempo = tempoInicial;
            
            // Esconder
            this.setVisible(false);
            
            // Posicionar
            this.posicionar();
            
            // Terminou de quebrar
            this.quebrando = false;
            this.aguardando = true;
        }
        else
        {
            // Ainda quebrando
            this.nextFrame();
        }        
    }
    
    private void posicionar()
    {
        this.sorteio = new Random();
        int areaUtil = (int)(sorteio.nextFloat() * (this.cerebro.cenario.getWidth() - this.getWidth()));
        int posX = (this.getWidth() / 2) + areaUtil;
        int posY = this.cerebro.cenario.getY() - this.getHeight();
        this.setRefPixelPosition(posX, posY);
    }
    
}