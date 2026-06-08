/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import javax.microedition.rms.*;
import java.io.*;
/**
 *
 * @author hanes
 */
public class BancoRecordes
{
    private RecordStore recordStore;
    private final String nomeRecordStore = "pinottiRecordStore";
    private int[] recordes;
    private final int quantidadeRecordes = 5;
    
    public BancoRecordes()
    {
        // Instanciar vetor
        recordes = new int[quantidadeRecordes];

        // Carregar ou criar Record Store
        try
        {
            this.abrir();
            // Iniciar record store com valores nulos (se nunca foi iniciado).
            if (this.recordStore.getNumRecords() == 0)
            {
                this.povoarRecordStore();
            }
            else
            {
                // Carregar records no vetor (valores existentes)
                this.extrairRecordes();
            }
        }
        catch (RecordStoreException rse)
        {}
    }
    
    public boolean novoRecorde(int pontos)
    {
        for (int i = 0; i < recordes.length; i++)
        {
            if (pontos > recordes[i])
                return true;
        }
        return false;
    }
    
    public void adicionarPontuacao(int pontos)
    {
        int indiceInsercao = 0;
        boolean inseriu = false;
        int[] recordesTemp = new int[this.quantidadeRecordes];
        
        // Verificar índice da inserção.
        for (int i = 0; i < recordes.length; i++)
        {
            if (pontos > recordes[i])
            {
                recordesTemp[i] = pontos;
                indiceInsercao = i;
                inseriu = true;
                break;
            }
            else
            {
                recordesTemp[i] = recordes[i];
            }
        }
        
        // Completar o resto do vetor.
        if (inseriu)
        {
            for (int i = indiceInsercao + 1; i < recordesTemp.length; i++)
                recordesTemp[i] = recordes[i - 1];
        }
        
        // Mudar vetor original
        recordes = recordesTemp;
        
        this.salvarRecordes();
    }
    
    public void imprimirRecordes()
    {
        String msg = "";
        
        this.extrairRecordes();
        
        try
        {
            msg = "Recordes armazenados em " + this.recordStore.getName() + ":\n";
            for (int i = 0; i < this.recordes.length; i++)
                msg += "[" + i + "] -> " + this.recordes[i] + "\n";
        }
        catch (RecordStoreException rse)
        {}
        
        System.out.println(msg);
    }
    
    private void povoarRecordStore()
    {
        this.abrir();
        
        ByteArrayOutputStream vetorBytesSaida = new ByteArrayOutputStream();
        DataOutputStream dadosSaida = new DataOutputStream(vetorBytesSaida);
        byte[] record = null;
        
        try
        {
            dadosSaida.writeInt(0);
            record = vetorBytesSaida.toByteArray();
        }
        catch(IOException ioe)
        {}
        finally
        {
            try
            {
                if (dadosSaida != null)
                    dadosSaida.close();
            }
            catch(IOException ioe)
            {}
        }
        
        try
        {
            for (int i = 0; i < this.quantidadeRecordes; i++)
            {
                this.recordStore.addRecord(record, 0, record.length);
                this.recordes[i] = 0;
            }
        }
        catch (RecordStoreException rse)
        {}
        finally
        {
            this.fechar();
        }
    }
    
    private void salvarRecordes()
    {
        ByteArrayOutputStream vetorBytesSaida = null;
        DataOutputStream dadosSaida = null;
        byte[] record = null;
        
        this.abrir();
        
        for (int i = 0; i < this.recordes.length; i++)
        {
            try
            {
                vetorBytesSaida = new ByteArrayOutputStream();
                dadosSaida = new DataOutputStream(vetorBytesSaida);
                dadosSaida.writeInt(this.recordes[i]);
                record = vetorBytesSaida.toByteArray();
            }
            catch(IOException ioe)
            {
            }
            finally
            {
                try
                {
                    if (dadosSaida != null)
                        dadosSaida.close();
                }
                catch(IOException ioe)
                {}
            }
            try
            {
                this.recordStore.setRecord(i + 1, record, 0, record.length);
            }
            catch (RecordStoreException rse)
            {}
        }
        
        this.fechar();
    }
    
    private void extrairRecordes()
    {
        this.abrir();
        
        DataInputStream dadosEntrada = null;
        
        try
        {
            for (int i = 0; i < this.quantidadeRecordes; i++)
            {
                try
                {
                    dadosEntrada = new DataInputStream(new ByteArrayInputStream(this.recordStore.getRecord(i + 1)));
                    this.recordes[i] = dadosEntrada.readInt();
                }
                catch(IOException ioe)
                {}
                finally
                {
                    try
                    {
                        dadosEntrada.close();
                    }
                    catch(IOException ioe)
                    {}
                }
            }
        }
        catch (RecordStoreException rse)
        {}
        finally
        {
            this.fechar();
        }
    }
    
    public int[] recuperarRecordes()
    {
        this.extrairRecordes();
        return this.recordes;
    }
    
    private void abrir()
    {
        // Carregar ou criar Record Store
        try
        {
            this.recordStore = RecordStore.openRecordStore(nomeRecordStore, true, RecordStore.AUTHMODE_PRIVATE, false);
        }
        catch (RecordStoreException rse)
        {
        }
    }
    
    private void fechar()
    {
        if (recordStore != null)
        {
            try
            {
                recordStore.closeRecordStore();
            }
            catch (RecordStoreException rse)
            {}
        }
    }
}
