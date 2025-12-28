package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class ReponseLIST_REPORTS implements Reponse, Serializable
{
    private byte[] dataCryptees;
    private byte[] hmac;

    public ReponseLIST_REPORTS(byte[] data, byte[] h)
    {
        dataCryptees = data;
        hmac = h;
    }

    public byte[] getDataCryptees()
    {
        return dataCryptees;
    }

    public byte[] getHmac()
    {
        return hmac;
    }
}