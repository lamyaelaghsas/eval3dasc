package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteEDIT_REPORT implements Requete, Serializable
{
    private byte[] dataCryptees;

    public RequeteEDIT_REPORT(byte[] data)
    {
        dataCryptees = data;
    }

    public byte[] getDataCryptees()
    {
        return dataCryptees;
    }
}