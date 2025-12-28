package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class ReponseEDIT_REPORT implements Reponse, Serializable
{
    private boolean succes;
    private String message;

    public ReponseEDIT_REPORT(boolean s, String m)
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