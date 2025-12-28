package protocol.ProtocoleMRPS;

import ServeurGeneriqueTCP.*;
import model.dao.*;
import model.entity.*;
import model.viewmodel.*;
import crypto.MyCrypto;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.*;
import java.net.Socket;
import java.security.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import javax.crypto.*;

public class MRPS implements Protocole
{
    private HashMap<String, Socket> clientsConnectes;
    private HashMap<String, SecretKey> clesSession;
    private HashMap<String, Integer> doctorIds = new HashMap<>();
    private Logger logger;
    private KeyStore keystore;
    private String keystorePassword;


    public MRPS(Logger log, String keystorePath, String keystorePass)
    {
        Security.addProvider(new BouncyCastleProvider());
        logger = log;
        clientsConnectes = new HashMap<>();
        clesSession = new HashMap<>();
        keystorePassword = keystorePass;

        try
        {
            keystore = KeyStore.getInstance("JKS");
            FileInputStream fis = new FileInputStream(keystorePath);
            keystore.load(fis, keystorePassword.toCharArray());
            fis.close();
        }
        catch (Exception e)
        {
            logger.Trace("Erreur chargement keystore : " + e.getMessage());
        }
    }

    @Override
    public String getNom()
    {
        return "MRPS";
    }


    @Override
    public synchronized Reponse TraiteRequete(Requete requete, Socket socket) throws FinConnexionException
    {
        if (requete instanceof RequeteLOGIN)
            return TraiteRequeteLOGIN((RequeteLOGIN) requete, socket);
        if (requete instanceof RequeteADD_REPORT)
            return TraiteRequeteADD_REPORT((RequeteADD_REPORT) requete, socket);
        if (requete instanceof RequeteEDIT_REPORT)
            return TraiteRequeteEDIT_REPORT((RequeteEDIT_REPORT) requete, socket);
        if (requete instanceof RequeteLIST_REPORTS)
            return TraiteRequeteLIST_REPORTS((RequeteLIST_REPORTS) requete, socket);
        if (requete instanceof RequeteLOGOUT)
            TraiteRequeteLOGOUT((RequeteLOGOUT) requete);
        return null;
    }

    private HashMap<String, Long> selsTemps = new HashMap<>();
    private HashMap<String, Double> selsAlea = new HashMap<>();
    private synchronized ReponseLOGIN TraiteRequeteLOGIN(RequeteLOGIN requete, Socket socket) throws FinConnexionException
    {
        logger.Trace("RequeteLOGIN reçue de " + requete.getLogin());

        try
        {
            UserDAO userDAO = UserDAO.getInstance();
            UserSearchVM usvm = new UserSearchVM();
            usvm.setLogin(requete.getLogin());
            ArrayList<User> users = userDAO.load(usvm);

            User user = users.get(0);
            String ipPortClient = socket.getInetAddress().getHostAddress() + "/" + socket.getPort();
            logger.Trace(requete.getLogin() + " correctement loggé de " + ipPortClient);
            if (users.isEmpty())
            {
                logger.Trace(requete.getLogin() + " --> utilisateur inconnu");
                throw new FinConnexionException(new ReponseLOGIN(false, null, 0, 0, -1));
            }


            // 2. le serveur génère le « sel » et l’envoie à l’application cliente
            if (requete.getDigestSale() == null)
            {
                // Construction du sel
                long temps = new Date().getTime();
                double alea = Math.random();

                selsTemps.put(requete.getLogin(), temps);
                selsAlea.put(requete.getLogin(), alea);

                logger.Trace("Sel généré et envoyé pour " + requete.getLogin());

                // Envoi du sel au client (pas encore de cle de session)
                return new ReponseLOGIN(true, null, temps, alea, -1);
            }

            // 4. le serveur vérifie le digest reçu
            // Récupération du sel
            Long temps = selsTemps.remove(requete.getLogin());
            Double alea = selsAlea.remove(requete.getLogin());

            if (temps == null || alea == null)
            {
                logger.Trace(requete.getLogin() + " --> pas de sel en mémoire");
                throw new FinConnexionException(new ReponseLOGIN(false, null, 0, 0, -1));
            }

            // Construction du digest local
            MessageDigest md = MessageDigest.getInstance("SHA-1", "BC");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            dos.writeUTF(requete.getLogin());
            dos.writeUTF(user.getPassword());
            dos.writeLong(temps);
            dos.writeDouble(alea);
            md.update(baos.toByteArray());
            byte[] digestLocal = md.digest();

            // Comparaison digest reçu et digest local
            if (!MessageDigest.isEqual(digestLocal, requete.getDigestSale()))
            {
                logger.Trace(requete.getLogin() + " --> mauvais mot de passe");
                throw new FinConnexionException(new ReponseLOGIN(false, null, 0, 0, -1));
            }

            // Génération d'une clé de session
            KeyGenerator cleGen = KeyGenerator.getInstance("DES","BC");
            cleGen.init(new SecureRandom());
            SecretKey cleSession = cleGen.generateKey();
            System.out.println("Génération d'une clé de session : " + cleSession);

            // Recuperation de la clé publique du client
            PublicKey clePubliqueClient = keystore.getCertificate("medecin").getPublicKey();
            System.out.println("Récupération clé publique du client : " + clePubliqueClient);

            // Cryptage asymétrique de la clé de session
            byte[] cleSessionCrypte;
            cleSessionCrypte = MyCrypto.CryptAsymRSA(clePubliqueClient, cleSession.getEncoded());
            System.out.println("Cryptage asymétrique de la clé de session : " + new String(cleSessionCrypte));

            clientsConnectes.put(requete.getLogin(), socket);
            clesSession.put(requete.getLogin(), cleSession);
            doctorIds.put(requete.getLogin(), user.getDoctorId());

            return new ReponseLOGIN(true, cleSessionCrypte, temps, alea, user.getDoctorId());
        }
        catch (Exception e)
        {
            logger.Trace("Erreur LOGIN : " + e.getMessage());
            throw new FinConnexionException(new ReponseLOGIN(false, null, 0, 0, -1));
        }
    }


    private synchronized ReponseADD_REPORT TraiteRequeteADD_REPORT(RequeteADD_REPORT requete, Socket socket)
    {
        logger.Trace("RequeteADD_REPORT reçue");

        try {
            // Vérifier session
            String login = getLoginFromSocket(socket);
            if (login == null)
            {
                return new ReponseADD_REPORT(false, "Session non valide");
            }

            // Récupération de la clé de session
            SecretKey cleSession = clesSession.get(login);
            if (cleSession == null)
            {
                return new ReponseADD_REPORT(false, "Clé de session introuvable");
            }

            // Récupération de la clé publique du client
            PublicKey clePubliqueClient = keystore.getCertificate("medecin").getPublicKey();

            // Décryptage symétrique des données
            byte[] dataDecryptees = MyCrypto.DecryptSymDES(cleSession, requete.getDataCryptees());

            // Vérification de la signature
            if (!MyCrypto.VerifySignature(clePubliqueClient, dataDecryptees, requete.getSignature()))
            {
                return new ReponseADD_REPORT(false, "Signature invalide");
            }

            // Désérialisation du rapport
            ByteArrayInputStream bais = new ByteArrayInputStream(dataDecryptees);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Report report = (Report) ois.readObject();
            ois.close();


            ReportDAO reportDAO = ReportDAO.getInstance();
            if (!reportDAO.verifyDoctorPatientConsultation(report.getDoctorId(), report.getPatientId())) {
                return new ReponseADD_REPORT(false, "Aucune consultation trouvée entre ce médecin et ce patient");
            }
            reportDAO.save(report);
            return new ReponseADD_REPORT(true, "Rapport ajouté avec succès");
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return new ReponseADD_REPORT(false, "Erreur  lors de l'ajout du rapport : " + e.getMessage());
        }
    }


    private synchronized ReponseEDIT_REPORT TraiteRequeteEDIT_REPORT(RequeteEDIT_REPORT requete, Socket socket)
    {
        logger.Trace("RequeteEDIT_REPORT reçue");

        try
        {
            // Vérifier session
            String login = getLoginFromSocket(socket);
            if (login == null)
            {
                return new ReponseEDIT_REPORT(false, "Session non valide");
            }

            // Récupération de la clé de session
            SecretKey cleSession = clesSession.get(login);
            if (cleSession == null)
            {
                return new ReponseEDIT_REPORT(false, "Clé de session introuvable");
            }

            // Décryptage symétrique des données
            byte[] dataDecryptees = MyCrypto.DecryptSymDES(cleSession, requete.getDataCryptees());

            // Désérialisation du rapport
            ByteArrayInputStream bais = new ByteArrayInputStream(dataDecryptees);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Report report = (Report) ois.readObject();
            ois.close();

            ReportDAO reportDAO = ReportDAO.getInstance();
            reportDAO.save(report);
            return new ReponseEDIT_REPORT(true, "Rapport modifié avec succès");
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return new ReponseEDIT_REPORT(false, "Erreur lors de la modification : " + e.getMessage());
        }
    }


    private synchronized ReponseLIST_REPORTS TraiteRequeteLIST_REPORTS(RequeteLIST_REPORTS requete, Socket socket)
    {
        logger.Trace("RequeteLIST_REPORTS reçue");

        try
        {
            // Vérifier session
            String login = getLoginFromSocket(socket);
            if (login == null)
            {
                return new ReponseLIST_REPORTS(null, null);
            }

            // Récupération de la clé de session
            SecretKey cleSession = clesSession.get(login);
            if (cleSession == null)
            {
                return new ReponseLIST_REPORTS(null, null);
            }

            // Récupération du doctorId de l'utilisateur connecté
            Integer doctorId = doctorIds.get(login);

            // Charger les rapports
            ReportDAO reportDAO = ReportDAO.getInstance();
            ReportSearchVM rsvm = new ReportSearchVM();
            rsvm.setDoctorId(doctorId);
            if (requete.getPatientId() != null)
            {
                rsvm.setPatientId(requete.getPatientId());
            }
            ArrayList<Report> reports = reportDAO.load(rsvm);

            // Sérialisation de la liste des rapports
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(reports);
            oos.close();
            byte[] dataClaires = baos.toByteArray();

            // Cryptage symétrique des données
            byte[] dataCryptees = MyCrypto.CryptSymDES(cleSession, dataClaires);

            // Création du HMAC
            byte[] hmac = MyCrypto.CreateHMAC(cleSession, dataClaires);

            return new ReponseLIST_REPORTS(dataCryptees, hmac);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return new ReponseLIST_REPORTS(null, null);
        }
    }


    private synchronized void TraiteRequeteLOGOUT(RequeteLOGOUT requete) throws FinConnexionException
    {
        logger.Trace("RequeteLOGOUT reçue de " + requete.getLogin());
        clientsConnectes.remove(requete.getLogin());
        clesSession.remove(requete.getLogin());
        doctorIds.remove(requete.getLogin());
        logger.Trace(requete.getLogin() + " correctement déloggé");
        throw new FinConnexionException(null);
    }


    private String getLoginFromSocket(Socket socket)
    {
        String ipPort = socket.getInetAddress().getHostAddress() + "/" + socket.getPort();
        for (String login : clientsConnectes.keySet())
        {
            Socket s = clientsConnectes.get(login);
            String ipPortClient = s.getInetAddress().getHostAddress() + "/" + s.getPort();
            if (ipPortClient.equals(ipPort))
            {
                return login;
            }
        }
        return null;
    }


}