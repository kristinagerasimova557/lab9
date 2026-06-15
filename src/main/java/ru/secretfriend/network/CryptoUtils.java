package ru.secretfriend.network;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class CryptoUtils {
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    // Секретный ключ (в реальности должен согласовываться, для демо используем фиксированный)
    private static final byte[] FIXED_KEY = "SeCrEtKeY2024Tun".getBytes();

    private static SecretKeySpec getKeySpec() {
        return new SecretKeySpec(FIXED_KEY, ALGORITHM);
    }

    // Шифрование текста
    public static String encrypt(String input) {
        try {
            SecretKeySpec keySpec = getKeySpec();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encryptedBytes = cipher.doFinal(input.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return input; // fallback
        }
    }

    // Дешифрование текста
    public static String decrypt(String input) {
        try {
            SecretKeySpec keySpec = getKeySpec();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decodedBytes = Base64.getDecoder().decode(input);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            return input; // fallback
        }
    }

    // Проверка, зашифрована ли строка (для логов)
    public static boolean isEncrypted(String input) {
        return input.matches("^[A-Za-z0-9+/]+=*$") && input.length() > 20;
    }
}