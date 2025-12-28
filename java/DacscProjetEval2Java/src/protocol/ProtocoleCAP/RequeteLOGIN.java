package protocol.ProtocoleCAP;

import ServeurGeneriqueTCP.*;
import java.io.Serializable;

public class RequeteLOGIN implements Requete, Serializable
{
    private static final long serialVersionUID = 1L;
    private String login;
    private String password;

    public RequeteLOGIN(String l, String p)
    {
        login = l;
        password = p;
    }

    public String getLogin()
    {
        return login;
    }

    public String getPassword()
    {
        return password;
    }
}