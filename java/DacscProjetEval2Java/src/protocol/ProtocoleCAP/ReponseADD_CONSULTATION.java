package protocol.ProtocoleCAP;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class ReponseADD_CONSULTATION implements Reponse, Serializable
{
    private static final long serialVersionUID = 1L;
    private boolean succes;
    private String message;

    ReponseADD_CONSULTATION(boolean s, String m)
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