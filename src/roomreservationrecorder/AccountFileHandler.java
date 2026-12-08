
package roomreservationrecorder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountFileHandler {

    // SAVE ACCOUNTS IN YOUR DOCUMENTS FOLDER
    private static final Path ACCOUNT_FILE =
    Paths.get(
        System.getProperty("user.home"),
        "Documents",
        "FILE HANDLINGS DATU&LIBAGO",
        "accounts.txt"
    );

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // REGISTER ADMIN ACCOUNT
    public static boolean registerAccount(
        String username, char[] password)
        throws IOException, GeneralSecurityException {

        username = username.trim();

        if (username.isEmpty() ||
            username.contains("|") ||
            password == null || password.length == 0) {

            throw new IllegalArgumentException(
                "Invalid account information."
            );
        }

        Files.createDirectories(ACCOUNT_FILE.getParent());

        // CHECK DUPLICATE USERNAME
        if (Files.exists(ACCOUNT_FILE)) {

            try (BufferedReader reader =
                Files.newBufferedReader(
                    ACCOUNT_FILE, StandardCharsets.UTF_8)) {

                String line;

                while ((line = reader.readLine()) != null) {

                    String[] parts = line.split("\\|", -1);

                    if (parts.length == 3 &&
                        parts[0].equalsIgnoreCase(username)) {

                        return false;
                    }
                }
            }
        }

        // GENERATE RANDOM SALT
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        // HASH PASSWORD
        byte[] passwordHash = hashPassword(password, salt);

        // SAVE ACCOUNT
        try (BufferedWriter writer =
            Files.newBufferedWriter(
                ACCOUNT_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(
                username + "|" +
                toHex(salt) + "|" +
                toHex(passwordHash)
            );

            writer.newLine();
        }

        return true;
    }

    // VERIFY ADMIN LOGIN
    public static boolean authenticate(
        String username, char[] password)
        throws IOException, GeneralSecurityException {

        if (username == null || password == null ||
            !Files.exists(ACCOUNT_FILE)) {

            return false;
        }

        username = username.trim();

        try (BufferedReader reader =
            Files.newBufferedReader(
                ACCOUNT_FILE, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length != 3 ||
                    !parts[0].equalsIgnoreCase(username)) {

                    continue;
                }

                byte[] salt = fromHex(parts[1]);
                byte[] savedHash = fromHex(parts[2]);

                byte[] enteredHash =
                    hashPassword(password, salt);

                return MessageDigest.isEqual(
                    savedHash, enteredHash
                );
            }
        }

        return false;
    }

    // HASH PASSWORD
    private static byte[] hashPassword(
        char[] password, byte[] salt)
        throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
            password, salt, ITERATIONS, KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            return factory.generateSecret(spec).getEncoded();

        } finally {

            spec.clearPassword();
        }
    }

    // BYTE ARRAY TO HEXADECIMAL
    private static String toHex(byte[] bytes) {

        StringBuilder result = new StringBuilder();

        for (byte b : bytes) {
            result.append(
                String.format("%02x", b & 0xff)
            );
        }

        return result.toString();
    }

    // HEXADECIMAL TO BYTE ARRAY
    private static byte[] fromHex(String hex) {

        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException(
                "Invalid account file."
            );
        }

        byte[] result = new byte[hex.length() / 2];

        for (int i = 0; i < result.length; i++) {

            int index = i * 2;

            result[i] = (byte) Integer.parseInt(
                hex.substring(index, index + 2), 16
            );
        }

        return result;
    }
}
