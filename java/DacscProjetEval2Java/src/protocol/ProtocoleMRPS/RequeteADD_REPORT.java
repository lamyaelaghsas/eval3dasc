package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteADD_REPORT implements Requete, Serializable
{
    private byte[] dataCryptees;
    private byte[] signature;

    public RequeteADD_REPORT(byte[] data, byte[] sign)
    {
        dataCryptees = data;
        signature = sign;
    }

    public byte[] getDataCryptees()
    {
        return dataCryptees;
    }

    public byte[] getSignature()
    {
        return signature;
    }
}