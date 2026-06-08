/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.lcdui.*;
/**
 *
 * @author hanes
 */
public class Pontuacao extends PlacarPontos
{
    private final int passoY = 2;
    private final int ciclosSubida = 15;
    private int contaSubida;
    private boolean subindo;
    
    public Pontuacao(Image imagem, Cerebro cerebro)
    {
        super(imagem, 3, 0, cerebro); 
        super.zerarPlacar();
        this.desativar();
    }
    
    protected void atribuirPontos(Sapo sapo, Caixa caixa)
    {
        // Sobrecarregando método da classe mãe
        // Esse tipo de objeto não possui setRefPosition, logo devo achar
        // o seu centro e alinhá-lo pelo centro da caixa.
        int pontoCentralX = this.getWidth() / 2;
        int pontoCentralY = this.getHeight() / 2;
        this.setPosition(caixa.getRefPixelX() - pontoCentralX, caixa.getRefPixelY() - pontoCentralY);
        
        // Pontuação baseada na altura da caixa.
        int pontos = caixa.getRefPixelY() + 100;
        
        // Adicionar ao placar
        sapo.adicionarPontos(pontos);
        
        // Mostrar
        super.atribuirPontos("" + pontos);
        contaSubida = ciclosSubida;
        subindo = true;
    }
    
    protected void ativar(Sapo sapo, Caixa caixa)
    {        
        this.atribuirPontos(sapo, caixa);
        this.ativo = true;
        this.setVisible(true);
    }
    
    protected void desativar()
    {
        this.ativo = false;
        this.setVisible(ativo);
    }
    
    private void subir()
    {
        if (contaSubida > 0)
        {
            this.setPosition(this.getX(), this.getY() - passoY);
            contaSubida -= 1;
        }
        else
        {
            subindo = false;
            desativar();
        }
    }
    
    public void atribuirEstado()
    {
    }
    
    public void atualizarEstado()
    {
        if (this.ativo)
        {
            if (subindo)
                subir();
        }
    }
    
    public void retornarEstado()
    {
    }
    
}
