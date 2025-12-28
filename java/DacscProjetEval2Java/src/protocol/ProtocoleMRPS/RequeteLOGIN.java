package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteLOGIN implements Requete, Serializable
{
    private String login;
    private byte[] digestSale;
    private long temps;
    private double alea;

    public RequeteLOGIN(String l, byte[] digest, long t, double a)
    {
        login = l;
        digestSale = digest;
        temps = t;
        alea = a;
    }

    public String getLogin()
    {
        return login;
    }

    public byte[] getDigestSale()
    {
        return digestSale;
    }

    public long getTemps()
    {
        return temps;
    }

    public double getAlea()
    {
        return alea;
    }
}