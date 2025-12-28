package protocol.ProtocoleCAP;

import ServeurGeneriqueTCP.*;
import model.entity.Consultation;
import java.io.Serializable;

public class RequeteUPDATE_CONSULTATION implements Requete, Serializable
{
    private static final long serialVersionUID = 1L;
    private Consultation consultation;

    public RequeteUPDATE_CONSULTATION(Consultation c)
    {
        consultation = c;
    }

    public Consultation getConsultation()
    {
        return consultation;
    }
}