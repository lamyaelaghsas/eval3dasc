package view.clients;

import crypto.MyCrypto;
import protocol.ProtocoleMRPS.*;
import model.entity.Report;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.io.*;
import java.net.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.security.cert.*;
import java.sql.Date;
import java.util.ArrayList;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

public class ClientMRPS extends JFrame implements ActionListener
{
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private String username;
    private int doctorId;
    private SecretKey cleSession;
    private KeyStore keystore;
    private PrivateKey clePrivee;

    private JTextField txtIP;
    private JTextField txtPort;
    private JTextField txtLogin;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnLogout;

    private JTextField txtPatientId;
    private JTextField txtDate;
    private JTextArea txtRapport;
    private JButton btnAjouter;
    private JButton btnCharger;
    private JButton btnModifier;

    private JTable tableRapports;
    private DefaultTableModel modelTable;

    private JPanel panelConnexion;
    private JPanel panelRapports;


    //-------------FONTCTIONS------------------

    public ClientMRPS()
    {
        Security.addProvider(new BouncyCastleProvider());

        setTitle("Client Rapport Medical");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        chargerKeystore();

        setVisible(true);
    }

    private void chargerKeystore()
    {
        try
        {
            // Récupération de la clé privée de Medecin dans le keystore de Medecin
            keystore = KeyStore.getInstance("JKS");
            keystore.load(new FileInputStream("KeystoreMedecin.jks"), "PassMedecin".toCharArray());
            clePrivee = (PrivateKey) keystore.getKey("medecin", "PassMedecin".toCharArray());
        }
        catch(Exception e)
        {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur chargement keystore: " + e.getMessage());
        }
    }

    private void initComponents()
    {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        //------------CONNEXION---------------
        panelConnexion = new JPanel(new GridLayout(5, 2, 5, 5));
        panelConnexion.setBorder(BorderFactory.createTitledBorder("Connexion Médecin"));

        panelConnexion.add(new JLabel("IP Serveur:"));
        txtIP = new JTextField("localhost");
        panelConnexion.add(txtIP);

        panelConnexion.add(new JLabel("Port:"));
        txtPort = new JTextField("50004");
        panelConnexion.add(txtPort);

        panelConnexion.add(new JLabel("Login:"));
        txtLogin = new JTextField();
        panelConnexion.add(txtLogin);

        panelConnexion.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        panelConnexion.add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        panelConnexion.add(btnLogin);

        btnLogout = new JButton("Logout");
        btnLogout.addActionListener(this);
        btnLogout.setEnabled(false);
        panelConnexion.add(btnLogout);


        //---------RAPPORTS------------
        panelRapports = new JPanel(new BorderLayout(5, 5));
        panelRapports.setBorder(BorderFactory.createTitledBorder("Rapports Medicaux"));

        JPanel panelTop = new JPanel(new GridLayout(3, 2, 5, 5));
        panelTop.add(new JLabel("ID Patient:"));
        txtPatientId = new JTextField();
        panelTop.add(txtPatientId);

        panelTop.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField();
        panelTop.add(txtDate);

        panelTop.add(new JLabel("Texte du rapport:"));
        panelTop.add(new JLabel(""));

        txtRapport = new JTextArea(2, 30);
        JScrollPane scrollRapport = new JScrollPane(txtRapport);


        //---------Boutons---------
        JPanel panelButtons = new JPanel(new FlowLayout());
        btnAjouter = new JButton("Ajouter Rapport");
        btnAjouter.addActionListener(this);
        btnAjouter.setEnabled(false);
        panelButtons.add(btnAjouter);

        btnCharger = new JButton("Charger Rapports");
        btnCharger.addActionListener(this);
        btnCharger.setEnabled(false);
        panelButtons.add(btnCharger);

        btnModifier = new JButton("Modifier Rapport");
        btnModifier.addActionListener(this);
        btnModifier.setEnabled(false);
        panelButtons.add(btnModifier);


        //---------Tableau---------
        String[] colonnes = {"ID", "Patient ID", "Date", "Texte"};
        modelTable = new DefaultTableModel(colonnes, 0)
        {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableRapports = new JTable(modelTable);
        tableRapports.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTable = new JScrollPane(tableRapports);

        panelRapports.add(panelTop, BorderLayout.NORTH);
        panelRapports.add(scrollRapport, BorderLayout.CENTER);
        panelRapports.add(panelButtons, BorderLayout.SOUTH);

        mainPanel.add(panelConnexion, BorderLayout.NORTH);
        mainPanel.add(panelRapports, BorderLayout.CENTER);
        mainPanel.add(scrollTable, BorderLayout.SOUTH);

        add(mainPanel);
    }


    //-----------------BOUTONS---------------

    public void actionPerformed(ActionEvent e)
    {
        if(e.getSource() == btnLogin) login();
        else if(e.getSource() == btnLogout) logout();
        else if(e.getSource() == btnAjouter) ajouterRapport();
        else if(e.getSource() == btnCharger) chargerRapports();
        else if(e.getSource() == btnModifier) modifierRapport();
    }


    //----------------FONCTIONS POUR BOUTONS----------------

    private void login()
    {
        try
        {
            String ip = txtIP.getText();
            int port = Integer.parseInt(txtPort.getText());
            String login = txtLogin.getText();
            String password = new String(txtPassword.getPassword());

            socket = new Socket(ip, port);
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());


            // 1.le médecin envoie son login,
            RequeteLOGIN requete1 = new RequeteLOGIN(login, null, 0, 0);
            oos.writeObject(requete1);
            ReponseLOGIN reponse1 = (ReponseLOGIN) ois.readObject();

            if (!reponse1.isValide())
            {
                JOptionPane.showMessageDialog(this, "Médecin inconnu!", "Erreur", JOptionPane.ERROR_MESSAGE);
                socket.close();
                return;
            }

            //3. l’application cliente génère un digest
            // sel reçu du serveur
            long temps = reponse1.getTemps();
            double alea = reponse1.getAlea();

            // Construction du digest
            MessageDigest md = MessageDigest.getInstance("SHA-1", "BC");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            dos.writeUTF(login);
            dos.writeUTF(password);
            dos.writeLong(temps);
            dos.writeDouble(alea);
            md.update(baos.toByteArray());
            byte[] digest = md.digest();

            RequeteLOGIN requete2 = new RequeteLOGIN(login, digest, temps, alea);
            oos.writeObject(requete2);
            ReponseLOGIN reponse2 = (ReponseLOGIN) ois.readObject();

            if(reponse2.isValide())
            {
                this.username = login;
                doctorId = reponse2.getDoctorId();

                // Décryptage
                byte[] cleSessionCryptee = reponse2.getCleSessionCryptee();
                byte[] cleSessionBytes = MyCrypto.DecryptAsymRSA(clePrivee, cleSessionCryptee);
                cleSession = new SecretKeySpec(cleSessionBytes, "DES");

                btnLogin.setEnabled(false);
                btnLogout.setEnabled(true);
                btnAjouter.setEnabled(true);
                btnCharger.setEnabled(true);
                btnModifier.setEnabled(true);

            }
            else
            {
                JOptionPane.showMessageDialog(this,"Erreur de login !","Erreur...",JOptionPane.ERROR_MESSAGE);
                socket.close();
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void logout()
    {
        try
        {
            RequeteLOGOUT requete = new RequeteLOGOUT(username);
            oos.writeObject(requete);
            oos.close();
            ois.close();
            socket.close();

            btnLogin.setEnabled(true);
            btnLogout.setEnabled(false);
            btnAjouter.setEnabled(false);
            btnCharger.setEnabled(false);
            btnModifier.setEnabled(false);

            modelTable.setRowCount(0);
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }

    private void ajouterRapport()
    {
        try
        {
            int patientId = Integer.parseInt(txtPatientId.getText());
            Date dateReport = Date.valueOf(txtDate.getText());
            String texte = txtRapport.getText();

            Report report = new Report(null, doctorId, patientId, dateReport, texte);

            // Sérialisation rapport
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos2 = new ObjectOutputStream(baos);
            oos2.writeObject(report);
            oos2.close();
            byte[] rapportClair = baos.toByteArray();

            // Cryptage symétrique
            byte[] rapportCrypte = MyCrypto.CryptSymDES(cleSession, rapportClair);

            // Signature
            byte[] signatureBytes = MyCrypto.CreateSignature(clePrivee, rapportClair);

            RequeteADD_REPORT req = new RequeteADD_REPORT(rapportCrypte, signatureBytes);
            oos.writeObject(req);
            ReponseADD_REPORT rep = (ReponseADD_REPORT) ois.readObject();

            if(rep.isSucces())
            {
                JOptionPane.showMessageDialog(this,  rep.getMessage(), "Succès", JOptionPane.INFORMATION_MESSAGE);
                txtPatientId.setText("");
                txtDate.setText("");
                txtRapport.setText("");
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Erreur: " + rep.getMessage());
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void chargerRapports()
    {
        try
        {
            String patientIdStr = txtPatientId.getText().trim();
            Integer patientId = null;
            if(!patientIdStr.isEmpty())
            {
                patientId = Integer.parseInt(patientIdStr);
            }

            RequeteLIST_REPORTS req = new RequeteLIST_REPORTS(patientId);
            oos.writeObject(req);
            ReponseLIST_REPORTS rep = (ReponseLIST_REPORTS) ois.readObject();

            byte[] dataCryptee = rep.getDataCryptees();
            byte[] hmac = rep.getHmac();

            // Décryptage symétrique
            byte[] dataClaire = MyCrypto.DecryptSymDES(cleSession, dataCryptee);

            // Vérification HMAC
            if(!MyCrypto.VerifyHMAC(cleSession, dataClaire, hmac))
            {
                JOptionPane.showMessageDialog(this, "HMAC invalide!");
                return;
            }

            // Desérialisation ArrayList<Report>
            ByteArrayInputStream bais = new ByteArrayInputStream(dataClaire);
            ObjectInputStream ois2 = new ObjectInputStream(bais);


            ArrayList<Report> reports = (ArrayList<Report>) ois2.readObject();
            ois2.close();

            modelTable.setRowCount(0);

            for(Report r : reports)
            {
                Object[] row = {r.getId(), r.getPatientId(), r.getDateReport(), r.getReportText()};
                modelTable.addRow(row);
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void modifierRapport()
    {
        int selectedRow = tableRapports.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un rapport", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try
        {
            int reportId = (int) tableRapports.getValueAt(selectedRow, 0);
            int patientId = (int) tableRapports.getValueAt(selectedRow, 1);
            Date dateReport = (Date) tableRapports.getValueAt(selectedRow, 2);

            String nouveauTexte = JOptionPane.showInputDialog(this, "Nouveau texte:");

            if(nouveauTexte == null || nouveauTexte.trim().isEmpty())
                return;

            Report report = new Report(reportId, doctorId, patientId, dateReport, nouveauTexte);

            // Serialiser
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos2 = new ObjectOutputStream(baos);
            oos2.writeObject(report);
            oos2.close();
            byte[] dataClaire = baos.toByteArray();

            // Cryptage symétrique
            byte[] dataCryptee = MyCrypto.CryptSymDES(cleSession, dataClaire);

            RequeteEDIT_REPORT req = new RequeteEDIT_REPORT(dataCryptee);
            oos.writeObject(req);
            ReponseEDIT_REPORT rep = (ReponseEDIT_REPORT) ois.readObject();

            JOptionPane.showMessageDialog(this, rep.getMessage(), "Résultat", JOptionPane.INFORMATION_MESSAGE);

            if(rep.isSucces())
            {
                chargerRapports();
            }

        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            public void run()
            {
                new ClientMRPS();
            }
        });
    }

}