/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
import java.io.*;
/**
 *
 * @author Blogles
 */

public class Cerebro
{
    
    // Referência ao canvas que está atualizando a tela.
    private JogoMonoCanvas jogoMonoCanvas;
    private JogoMultiCanvas jogoMultiCanvas;
    
    // Tipo de partida.
    private int tipo;
    public static final int MASTER = 0;
    public static final int SLAVE = 1;
    public static final int MONO = 2;
    
    // Camadas na tela.
    private LayerManager camadas;
    
    // Teclas pressionadas no canvas.
    protected int tecla;
    protected int teclaMaster;
    protected int teclaSlave;
    
    // Imagens para os objetos.
    private Image imagemSapoMaster, imagemSapoSlave, imagemCaixa,
                  imagemCenario, imagemAlgarismos, imagemCoracaoVermelho, 
                  imagemCoracaoDourado, imagemPeixe, imagemNuvem, imagemRaio,
                  imagemFogo, imagemMina, imagemIconeMina, imagemLetreiro;
    
    // Objetos na tela.
    protected BancoRecordes bancoRecordes;
    protected Sapo[] sapos;
    protected Caixa caixaMosquito, caixaCoracao, caixaFogo, caixaPeixe, caixaNuvem, caixaMina;
    protected PlacarPontos placarPontosMaster, placarPontosSlave;
    protected Pontuacao pontuacao;
    protected PlacarVidas placarVidasMaster, placarVidasSlave;
    protected PlacarMinas placarMinasMaster, placarMinasSlave;
    protected Coracao coracao;
    protected Cenario cenario;
    protected Peixe peixe;
    protected Nuvem nuvem;
    protected Raio raio;
    protected Fogo fogo;
    protected Mina[] minas;
    protected Relogio relogio;
    protected Icone iconeMinaMaster, iconeMinaSlave;
    protected Letreiro letreiro;
    
    public Cerebro(GameCanvas jogoCanvas, int tipo)
    { 
        this.tipo = tipo;
        switch (this.tipo)
        {
            case Cerebro.MONO:
                this.jogoMonoCanvas = (JogoMonoCanvas)jogoCanvas;
                break;
            case Cerebro.MASTER:
                this.jogoMultiCanvas = (JogoMultiCanvas)jogoCanvas;
                break;
            case Cerebro.SLAVE:
                this.jogoMultiCanvas = (JogoMultiCanvas)jogoCanvas;
                break;
        }
    }
    
    private void criarImagens()
    {
        try
        {
            imagemCenario = Image.createImage("/imagens/cenario.png");
            imagemAlgarismos = Image.createImage("/imagens/algarismos.png");
            imagemCoracaoVermelho = Image.createImage("/imagens/vida.png");
            imagemCoracaoDourado = Image.createImage("/imagens/coracao.png");
            imagemSapoMaster = Image.createImage("/imagens/sapoMaster.png");
            imagemSapoSlave = Image.createImage("/imagens/sapoSlave.png");
            imagemCaixa = Image.createImage("/imagens/caixa.png");
            imagemFogo = Image.createImage("/imagens/fogo.png");
            imagemPeixe = Image.createImage("/imagens/piranha.png");
            imagemNuvem = Image.createImage("/imagens/nuvem.png");
            imagemRaio = Image.createImage("/imagens/raio.png");
            imagemMina = Image.createImage("/imagens/mina.png");
            imagemIconeMina = Image.createImage("/imagens/iconeMina.png");
            imagemLetreiro = Image.createImage("/imagens/alfabeto.png");
        } 
        catch (IOException ioe)
        {
            ioe.printStackTrace();
        }
        catch (NullPointerException npe)
        {
            npe.printStackTrace();
        }
    }
    
    private void criarObjetos()
    {
        cenario = new Cenario(imagemCenario);
        letreiro = new Letreiro(imagemLetreiro, this);
        pontuacao = new Pontuacao(imagemAlgarismos, this);
        
        if (this.tipo == Cerebro.MONO)
        {
            this.bancoRecordes = new BancoRecordes();
            this.sapos = new Sapo[1];
            placarPontosMaster = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.DIREITA, this);
            placarVidasMaster = new PlacarVidas(imagemCoracaoVermelho, 3, PlacarVidas.DIREITA, this);
            this.sapos[MASTER] = new Sapo(imagemSapoMaster, Cerebro.MASTER, this);
            caixaMosquito = new Caixa(Caixa.CAIXA_MOSQUITO, imagemCaixa, this);
            coracao = new Coracao(imagemCoracaoDourado, this);
            caixaCoracao = new Caixa(Caixa.CAIXA_CORACAO, imagemCaixa, this);
            fogo = new Fogo(imagemFogo, this);
            caixaFogo = new Caixa(Caixa.CAIXA_FOGO, imagemCaixa, this);
            peixe = new Peixe(imagemPeixe, this);
            caixaPeixe = new Caixa(Caixa.CAIXA_PEIXE, imagemCaixa, this);
            raio = new Raio(imagemRaio, this);
            nuvem = new Nuvem(imagemNuvem, this);
            caixaNuvem = new Caixa(Caixa.CAIXA_NUVEM, imagemCaixa, this);
        }
        else
        {
            // Dois sapos
            this.sapos = new Sapo[2];

            // O mesmo para os dois placares.
            // Funcionará como uma "central" de minas a ser consultada.
            this.minas = new Mina[6];
            for (int i = 0; i < this.minas.length; i++)
                this.minas[i] = new Mina(imagemMina, this);

            placarPontosMaster = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.DIREITA, this);
            placarVidasMaster = new PlacarVidas(imagemCoracaoVermelho, 3, PlacarVidas.DIREITA, this);
            placarMinasMaster = new PlacarMinas(imagemAlgarismos, PlacarMinas.DIREITA, this);
            
            placarPontosSlave = new PlacarPontos(imagemAlgarismos, 4, PlacarPontos.ESQUERDA, this);
            placarVidasSlave = new PlacarVidas(imagemCoracaoVermelho, 3, PlacarVidas.ESQUERDA, this);
            placarMinasSlave = new PlacarMinas(imagemAlgarismos, PlacarMinas.ESQUERDA, this);

            this.sapos[MASTER] = new Sapo(imagemSapoMaster, Cerebro.MASTER, this);
            this.sapos[SLAVE] = new Sapo(imagemSapoSlave, Cerebro.SLAVE, this);

            iconeMinaMaster = new Icone(imagemIconeMina, 31, 14, this);
            iconeMinaSlave = new Icone(imagemIconeMina, 31, 14, this);

            caixaMosquito = new Caixa(Caixa.CAIXA_MOSQUITO, imagemCaixa, this);
            coracao = new Coracao(imagemCoracaoDourado, this);
            caixaCoracao = new Caixa(Caixa.CAIXA_CORACAO, imagemCaixa, this);

            caixaMina = new Caixa(Caixa.CAIXA_MINA, imagemCaixa, this);
            relogio = new Relogio(imagemAlgarismos, this, jogoMultiCanvas.framesPorSegundo());
        }
    }
    
    private void montarCena()
    {
        camadas = new LayerManager();
        
        if (this.tipo == Cerebro.MONO)
        {
            camadas.append(letreiro);
            camadas.append(placarVidasMaster);
            camadas.append(placarPontosMaster);       
            camadas.append(peixe);
            camadas.append(nuvem);
            camadas.append(raio);
            camadas.append(sapos[MASTER]);
            camadas.append(coracao);
            camadas.append(pontuacao);
            camadas.append(fogo);
            camadas.append(caixaNuvem);
            camadas.append(caixaPeixe);
            camadas.append(caixaFogo);
            camadas.append(caixaMosquito);
            camadas.append(caixaCoracao);
        }
        else
        {
            camadas.append(letreiro);
            camadas.append(relogio);
            camadas.append(placarVidasMaster);
            camadas.append(placarVidasSlave);
            camadas.append(placarPontosMaster);
            camadas.append(placarPontosSlave);
            camadas.append(iconeMinaMaster);
            camadas.append(iconeMinaSlave);
            camadas.append(placarMinasMaster);
            camadas.append(placarMinasSlave);
            camadas.append(sapos[MASTER]);
            camadas.append(sapos[SLAVE]);
            camadas.append(coracao);
            camadas.append(pontuacao);
            camadas.append(caixaMina);
            camadas.append(caixaMosquito);
            camadas.append(caixaCoracao);
            for (int i = 0; i < this.minas.length; i++)
                camadas.append(this.minas[i]);
        }
        camadas.append(cenario);
    }
    
    protected void criarJogo()
    {
        // Imagens dos objetos
        this.criarImagens();
        // Objetos
        this.criarObjetos();
        // Camadas
        this.montarCena();
    }
    
    protected LayerManager retornarCamadas()
    {
        return this.camadas;
    }
    
    protected void ativarObjetos()
    {
        if (this.tipo == Cerebro.MONO)
        {
            // Tornar objetos ativos
            sapos[MASTER].ativar();
            placarPontosMaster.ativar();
            placarVidasMaster.ativar();
            caixaNuvem.ativar();
            caixaPeixe.ativar();
            caixaFogo.ativar();        
            caixaMosquito.ativar();
            caixaCoracao.ativar();
        }
        else
        {
            sapos[MASTER].ativar();
            sapos[SLAVE].ativar();
            placarPontosMaster.ativar();
            placarVidasMaster.ativar();
            placarMinasMaster.ativar();
            placarPontosSlave.ativar();
            placarVidasSlave.ativar();
            placarMinasSlave.ativar();
            iconeMinaMaster.ativar(placarMinasMaster, Icone.DIREITA);
            iconeMinaSlave.ativar(placarMinasSlave, Icone.ESQUERDA);
            caixaMina.ativar();      
            caixaMosquito.ativar();
            caixaCoracao.ativar();
            relogio.ativar();
        }
    }
    
    public void atualizarEstados()
    {
        if (this.tipo == Cerebro.MONO)
        {
            sapos[MASTER].atualizarEstadoTecla(this.tecla);
            fogo.atualizarEstado();
            nuvem.atualizarEstado();
            peixe.atualizarEstado();
            caixaNuvem.atualizarEstado();
            raio.atualizarEstado();
            caixaPeixe.atualizarEstado();
            caixaCoracao.atualizarEstado();
            caixaMosquito.atualizarEstado();
            caixaFogo.atualizarEstado();
            coracao.atualizarEstado();
            pontuacao.atualizarEstado();
            letreiro.atualizarEstado();
        }
        else
        {
            relogio.atualizarEstado();
            sapos[MASTER].atualizarEstadoTecla(this.teclaMaster);
            sapos[SLAVE].atualizarEstadoTecla(this.teclaSlave);
            
            caixaMina.atualizarEstado();
            caixaCoracao.atualizarEstado();
            caixaMosquito.atualizarEstado();
            for (int i = 0; i < this.minas.length; i++)
            {
                if (this.minas[i].ativo)
                    this.minas[i].atualizarEstado();
            }
            coracao.atualizarEstado();
            pontuacao.atualizarEstado();
            letreiro.atualizarEstado();
        }
    }
    
    public void atribuirEstados(String estados)
    {
        // Slave
    }
    
    public String recuperarEstados()
    {
        // Master
        String estados = "";
        return estados;
    }
    
    public void finalizarJogo()
    {
        if (this.tipo == Cerebro.MONO)
        {
            // Tornar principais objetos inativos
            sapos[MASTER].desativar();
            letreiro.ativar("game over!", Letreiro.INFINITO);
            // Gravar pontuação se atingir certo limiar
            this.bancoRecordes.adicionarPontuacao(this.placarPontosMaster.recuperarPontos());
        }
        else
        {
            sapos[MASTER].desativar();
            sapos[SLAVE].desativar();
            
            // Verificar quem ganhou
            int pontosMaster = this.placarPontosMaster.recuperarPontos();
            int pontosSlave = this.placarPontosSlave.recuperarPontos();
            String mensagemMaster = "";
            String mensagemSlave = "";
            
            if (pontosMaster > pontosSlave)
            {
                // Master venceu
                mensagemMaster = "You win!";
                mensagemSlave = "You lose!";
            }
            else if (pontosMaster < pontosSlave)
            {
                // Slave venceu
                mensagemMaster = "You lose!";
                mensagemSlave = "You win!";
            }
            else if (pontosMaster == pontosSlave)
            {
                // Empate
                mensagemMaster = "deuce!";
                mensagemSlave = "deuce!";
            }
            
            if (this.tipo == MASTER)
                this.letreiro.ativar(mensagemMaster, Letreiro.INFINITO);
            else
                this.letreiro.ativar(mensagemSlave, Letreiro.INFINITO);
        }
    }
    
    public void capturarTecla(int tecla)
    {
        this.tecla = tecla;
    }
    
    public void capturarTeclaMaster(int tecla)
    {
        this.teclaMaster = tecla;
    }
    
    public void capturarTeclaSlave(int tecla)
    {
        this.teclaSlave = tecla;
    }
}
