package crypto;

import java.security.*;
import javax.crypto.*;

public class MyCrypto
{

    public static byte[] CryptSymDES(SecretKey cle, byte[] data) throws Exception
    {
        Cipher chiffrementE = Cipher.getInstance("DES/ECB/PKCS5Padding", "BC");
        chiffrementE.init(Cipher.ENCRYPT_MODE, cle);
        return chiffrementE.doFinal(data);
    }

    public static byte[] DecryptSymDES(SecretKey cle, byte[] data) throws Exception
    {
        Cipher chiffrementD = Cipher.getInstance("DES/ECB/PKCS5Padding", "BC");
        chiffrementD.init(Cipher.DECRYPT_MODE, cle);
        return chiffrementD.doFinal(data);
    }

    public static byte[] CryptAsymRSA(PublicKey cle, byte[] data) throws Exception
    {
        Cipher chiffrementE = Cipher.getInstance("RSA/ECB/PKCS1Padding", "BC");
        chiffrementE.init(Cipher.ENCRYPT_MODE, cle);
        return chiffrementE.doFinal(data);
    }

    public static byte[] DecryptAsymRSA(PrivateKey cle, byte[] data) throws Exception
    {
        Cipher chiffrementD = Cipher.getInstance("RSA/ECB/PKCS1Padding", "BC");
        chiffrementD.init(Cipher.DECRYPT_MODE, cle);
        return chiffrementD.doFinal(data);
    }


    public static byte[] CreateHMAC(SecretKey cle, byte[] data) throws Exception
    {
        // Construction du HMAC
        Mac hm = Mac.getInstance("HMAC-MD5", "BC");
        hm.init(cle);
        hm.update(data);
        return hm.doFinal();
    }

    public static boolean VerifyHMAC(SecretKey cle, byte[] data, byte[] hmacRecu) throws Exception
    {
        byte[] hmacLocal = CreateHMAC(cle, data);
        // Comparaison HMAC reçu et HMAC local
        return MessageDigest.isEqual(hmacLocal, hmacRecu);
    }

    public static byte[] CreateSignature(PrivateKey clePrivee, byte[] data) throws Exception
    {
        // Creation de la signature
        System.out.println("Création de la signature...");
        Signature s1 = Signature.getInstance("SHA1withRSA","BC");
        s1.initSign(clePrivee);
        s1.update(data);
        return s1.sign();
    }

    public static boolean VerifySignature(PublicKey clePublique, byte[] data, byte[] signature) throws Exception
    {
        // Vérification de la signature
        System.out.println("Vérification de la signature...");
        Signature s2 = Signature.getInstance("SHA1withRSA","BC");
        s2.initVerify(clePublique);
        s2.update(data);
        return s2.verify(signature);
    }
}