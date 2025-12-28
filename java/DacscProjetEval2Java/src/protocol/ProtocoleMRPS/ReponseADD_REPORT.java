package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class ReponseADD_REPORT implements Reponse, Serializable
{
    private boolean succes;
    private String message;

    public ReponseADD_REPORT(boolean s, String m)
    {
        succes = s;
        message = m;
    }

    public boolean isSucces()
    {
        return succes;
    }

    public String getMessage()
    {
        return message;
    }
}