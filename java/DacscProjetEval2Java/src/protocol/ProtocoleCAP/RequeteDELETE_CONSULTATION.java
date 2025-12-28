package protocol.ProtocoleCAP;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteDELETE_CONSULTATION implements Requete, Serializable
{
    private static final long serialVersionUID = 1L;
    private int consultationId;

    public RequeteDELETE_CONSULTATION(int id)
    {
        consultationId = id;
    }

    public int getConsultationId()
    {
        return consultationId;
    }
}