/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import javax.microedition.lcdui.game.*;
import javax.bluetooth.*;
import javax.microedition.io.*;
import java.io.*;
import java.util.*;

/**
 *
 * @author hanes
 */
public class BluetoothCanvas extends GameCanvas implements DiscoveryListener
{
    
    protected int tipo;
    public static final int MASTER = 0;
    public static final int SLAVE = 1;
    private boolean procurando;
        
    private int modoDescobertaInicial;
    private LocalDevice aparelhoLocal;
    private Vector aparelhosRemotos;
    private DiscoveryAgent buscador;
    
    // Número aleatório
    private static final String UUID = "00000000000000000000ABCDEF1234";
    private static final String URL = "btspp://localhost:" + UUID;
    private String remotoURL;
    
    StreamConnection connection = null;
    DataOutputStream caixaSaida;
    DataInputStream caixaEntrada;

    public BluetoothCanvas(int tipo)
    {
        super(true);
        this.tipo = tipo;
        aparelhosRemotos = new Vector(0);
    }
    
    protected void enviar(String mensagem)
    {
        if (connection != null)
        {
            if (caixaSaida != null)
            {
                try
                {
                    caixaSaida.writeUTF(mensagem);
                    caixaSaida.flush();
                }
                catch (IOException ioe)
                {
                    ioe.printStackTrace();
                }
            }
        }
    }
    
    protected String receber()
    {
        String mensagem = "";
        if (connection != null)
        {
            if (caixaEntrada != null)
            {
                try
                {
                    mensagem = caixaEntrada.readUTF();
                }
                catch (IOException ioe)
                {
                    ioe.printStackTrace();
                }
            }
        }
        return mensagem;
    }
    
    protected void master()
    {
        try
        {
            aparelhoLocal = LocalDevice.getLocalDevice();
            // Tornar-se invisível (OK)
            modoDescobertaInicial = aparelhoLocal.getDiscoverable();
            aparelhoLocal.setDiscoverable(DiscoveryAgent.NOT_DISCOVERABLE);
            // Inquiry (OK)
            buscador = aparelhoLocal.getDiscoveryAgent();
            procurando = buscador.startInquiry(DiscoveryAgent.GIAC, this);
            while (procurando)
            {
                // Inquiry em andamento
            }
            // Procurar serviço
            UUID[] uuidset = new UUID[]{new UUID(BluetoothCanvas.UUID, false)};
            buscador.searchServices(null, uuidset, (RemoteDevice)aparelhosRemotos.elementAt(0), this);
            while (connection == null)
            {
                // Aguardar.
            }
            caixaSaida = connection.openDataOutputStream();
            caixaEntrada = connection.openDataInputStream();
        }
        catch (BluetoothStateException bse) {}
        catch (IOException ioe) {}
    }
    
    protected void slave()
    {
        try
        {
            aparelhoLocal = LocalDevice.getLocalDevice();
            // Ficar visível
            aparelhoLocal.setDiscoverable(DiscoveryAgent.GIAC);
            try
            {
                StreamConnectionNotifier notifier = (StreamConnectionNotifier)Connector.open(URL);
                connection = notifier.acceptAndOpen();
                caixaSaida = connection.openDataOutputStream();
                caixaEntrada = connection.openDataInputStream();
            }
            catch (IOException ioe) {}
        }
        catch (BluetoothStateException bse) {}
    }
    
    // Interface implementada para o MASTER ----------------------------------
    
    public void deviceDiscovered(RemoteDevice btDevice, DeviceClass cod)
    {
        // Se é um dispositivo do mesmo tipo (celular)
        if (cod.getMajorDeviceClass() == aparelhoLocal.getDeviceClass().getMajorDeviceClass())
        {
            // Se não existir na lita insere
            if (!aparelhosRemotos.contains(btDevice))
                aparelhosRemotos.addElement(btDevice);
        }
    }
    
    public void servicesDiscovered(int transID, ServiceRecord[] servRecord)
    {
        if (servRecord.length > 0)
            remotoURL = servRecord[0].getConnectionURL(ServiceRecord.NOAUTHENTICATE_NOENCRYPT, false);
    }
    
    public void serviceSearchCompleted(int transID, int respCode)
    {
        try
        {
            connection = (StreamConnection)Connector.open(remotoURL);
        }
        catch (IOException ioe)
        {}
    }
    
    public void inquiryCompleted(int discType)
    {
        procurando = false;
    }
}