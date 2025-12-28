package protocol.ProtocoleCAP;

import ServeurGeneriqueTCP.*;
import model.entity.Consultation;
import java.io.Serializable;

public class RequeteADD_CONSULTATION implements Requete, Serializable
{
    private static final long serialVersionUID = 1L;
    private Consultation consultation;

    public RequeteADD_CONSULTATION(Consultation c)
    {
        consultation = c;
    }

    public Consultation getConsultation()
    {
        return consultation;
    }
}