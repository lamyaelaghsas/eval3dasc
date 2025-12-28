package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteLIST_REPORTS implements Requete, Serializable
{
    private Integer patientId;

    public RequeteLIST_REPORTS(Integer pId)
    {
        patientId = pId;
    }

    public Integer getPatientId()
    {
        return patientId;
    }
}