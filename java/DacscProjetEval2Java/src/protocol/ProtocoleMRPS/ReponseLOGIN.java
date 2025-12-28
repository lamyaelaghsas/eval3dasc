package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class ReponseLOGIN implements Reponse, Serializable
{
    private boolean valide;
    private byte[] cleSessionCryptee;
    private long temps;
    private double alea;
    private int doctorId;

    public ReponseLOGIN(boolean v, byte[] cle, long t, double a, int docId)
    {
        valide = v;
        cleSessionCryptee = cle;
        temps = t;
        alea = a;
        doctorId = docId;
    }

    public boolean isValide()
    {
        return valide;
    }

    public byte[] getCleSessionCryptee()
    {
        return cleSessionCryptee;
    }

    public long getTemps()
    {
        return temps;
    }

    public double getAlea()
    {
        return alea;
    }

    public int getDoctorId()
    {
        return doctorId;
    }
}