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
public class Sapo extends Objeto{

    private int tipo;
    private int tecla;
    private boolean viradoDireita;
    private final int[] sequenciaAndar = {0,1,2};
    private final int[] sequenciaPular = {3,4};
    private final int[] passosYPulo = {25, 10, 5, 2, 1};
    private final int[] sequenciaVoar = {7,8};
    private final int[] sequenciaMorrer = {5,6};
    
    private boolean pulando, subindo, descendo, morrendo, voando;
    
    private int contaPulo = 0;
    private final int ciclosMorte = 6;
    private int contaMorte;
    
    public Sapo(Image imagem, int tipo, Cerebro cerebro)
    {
        super(imagem, cerebro, 39, 30);
        
        this.tipo = tipo;
        // Sequência inicial
        this.setFrameSequence(sequenciaAndar);
        this.setFrame(0);
        // Passada do movimento (pixels)
        this.passoX = 5;
        this.passoY = 5;
    }
    
    public void ativar()
    {
        // # posicionar
        posicionar();
//        pulando = false;
//        subindo = false;
//        descendo = false;
//        voando = false;
        super.ativar();
    }
    
    private void posicionar()
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.setRefPixelPosition((this.cerebro.cenario.getWidth() / 2) + this.getWidth(), this.cerebro.cenario.alturaPonte);
                break;
            case Cerebro.SLAVE:
                this.setRefPixelPosition((this.cerebro.cenario.getWidth() / 2) - this.getWidth(), this.cerebro.cenario.alturaPonte);
                this.setTransform(Sprite.TRANS_MIRROR);
                break;
        }
    }
    
    private void moverDireita()
    {
        // Espelhar para a direita
        this.setTransform(Sprite.TRANS_NONE);
        this.setTransform(Sprite.TRANS_MIRROR);
        this.nextFrame();
        if (this.getX() < this.cerebro.cenario.limiteDireito - this.getWidth())
        {
            this.setRefPixelPosition(this.getRefPixelX() + passoX, this.getRefPixelY());
        }
        this.viradoDireita = true;
    }
    
    private void moverEsquerda()
    {
        // Resetar posição (originalmente começa para a esquerda)
        this.setTransform(Sprite.TRANS_NONE);
        this.nextFrame();
        if (this.getX() > this.cerebro.cenario.limiteEsquerdo)
        {
            this.setRefPixelPosition(this.getRefPixelX() - passoX, this.getRefPixelY()); 
        }
        this.viradoDireita = false;
    }
    
    private void pular()
    {
        /*
         * Para aumentar o número de etapas do pulo basta
         * acrescentar números no vetor 'passosYPulo' lá em cima
         */
        if (subindo)
        {
            this.setFrame(0);
            
            if (contaPulo <= (passosYPulo.length - 1))
            {
                this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() - passosYPulo[contaPulo]);
                contaPulo += 1;
            }
            else
            {
                subindo = false;
                descendo = true;
            }
        }
        else if (descendo)
        {
            this.setFrame(1);
            if (contaPulo > 0)
            {
                contaPulo -= 1;
                this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() + passosYPulo[contaPulo]);
            }
            else
            {
                this.setFrameSequence(sequenciaAndar);
                contaPulo = 0;
                subindo = false;
                descendo = false;
                pulando = false;
            }
        }
    }
    
    protected void adicionarMina()
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.cerebro.placarMinasMaster.adicionarMina();
                break;
            case Cerebro.SLAVE:
                this.cerebro.placarMinasSlave.adicionarMina();
                break;
        }
    }
    
    private void soltarMina()
    {
        if (this.cerebro.minas != null)
        {
            switch (this.tipo)
            {
                case Cerebro.MASTER:
                    this.cerebro.placarMinasMaster.subtrairMina(this);
                    break;
                case Cerebro.SLAVE:
                    this.cerebro.placarMinasSlave.subtrairMina(this);
                    break;
            }
        }
    }
    
    protected boolean viradoDireita()
    {
        return this.viradoDireita;
    }
    
    protected void causarDano()
    {
        if (!morrendo)
        {
            this.setFrameSequence(sequenciaMorrer);
            contaMorte = ciclosMorte;
            morrendo = true;
        }
    }
    
    private void morrer()
    {
        // Sapo começa morrendo e depois voando como anjo.
        if (!voando)
        {
            // Contagem regressiva para mostrar sapo anjo.
            if (contaMorte > 0)
            {
                this.nextFrame();
                contaMorte--;
            }
            else
            {
                this.setFrameSequence(sequenciaVoar);
                voando = true;
            }
        }
        else
        {
            // Sapo voando para o céu.
            if (this.getRefPixelY() > 0)
            {
                this.nextFrame();
                this.setRefPixelPosition(this.getRefPixelX(), this.getRefPixelY() - passoY);
            }
            else
            {
                this.subtrairVida();
                this.setFrameSequence(sequenciaAndar);
                contaPulo = 0;
                pulando = false;
                subindo = false;
                descendo = false;
                voando = false;
                morrendo = false;
                posicionar();
            }
        }
    }
    
    public boolean estaMorrendo()
    {
        return this.morrendo;
    }
    
    protected void adicionarPontos(int pontos)
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.cerebro.placarPontosMaster.adicionarPontos(pontos);
                break;
            case Cerebro.SLAVE:
                this.cerebro.placarPontosSlave.adicionarPontos(pontos);
                break;
        }
    }
    
    protected void zerarPontos()
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.cerebro.placarPontosMaster.zerarPlacar();
                break;
            case Cerebro.SLAVE:
                this.cerebro.placarPontosSlave.zerarPlacar();
                break;
        }
        this.cerebro.letreiro.ativar("Points lost!", Letreiro.FINITO);
    }
    
    protected void adicionarVida()
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.cerebro.placarVidasMaster.adicionarVida();
                break;
            case Cerebro.SLAVE:
                this.cerebro.placarVidasSlave.adicionarVida();
                break;
        }
    }
    
    protected void subtrairVida()
    {
        switch (this.tipo)
        {
            case Cerebro.MASTER:
                this.cerebro.placarVidasMaster.subtrairVida();
                break;
            case Cerebro.SLAVE:
                this.cerebro.placarVidasSlave.subtrairVida();
                break;
        }
    }
    
    public void atribuirEstado()
    {}
    
    public void atualizarEstadoTecla(int tecla)
    {
        this.tecla = tecla;
        this.atualizarEstado();
    }
    
    public void atualizarEstado()
    {
        // # Verificar se morreu
        if (this.ativo)
        {
            if (!morrendo)
            {
                // Capturar teclas
                switch (this.tecla)
                {
                    case GameCanvas.LEFT_PRESSED:
                        moverEsquerda();
                        break;
                    case GameCanvas.RIGHT_PRESSED:
                        moverDireita();
                        break;
                    case GameCanvas.UP_PRESSED:
                        if (!pulando)
                        {
                            this.setFrameSequence(sequenciaPular);
                            pulando = true;
                            subindo = true;
                        }
                        break;
                    case GameCanvas.DOWN_PRESSED:
                        soltarMina();
                        break;
                    default:
                        if (!pulando)
                        {
                            this.setFrameSequence(sequenciaAndar);
                            this.setFrame(0);
                        }
                        break;
                }
                if (pulando)
                    pular();
            }
            else
            {
                morrer();
            }
        }
    }
    
    public void retornarEstado()
    {}

}
