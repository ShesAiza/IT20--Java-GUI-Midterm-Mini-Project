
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
import java.util.ArrayList;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountFileHandler {

    private static final Path ACCOUNT_FILE =
        Paths.get(
            System.getProperty("user.home"),
            "Documents",
            "FILE HANDLINGS DATU&LIBAGO",
            "accounts.txt"
        );

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // ACCOUNT RECORD
    private static class AccountRecord {

        String username;
        byte[] salt;
        byte[] passwordHash;

        AccountRecord(String username, byte[] salt,
                      byte[] passwordHash) {

            this.username = username;
            this.salt = salt;
            this.passwordHash = passwordHash;
        }
    }

    // REGISTER NEW ACCOUNT
    public static boolean registerAccount(
        String username, char[] password)
        throws IOException, GeneralSecurityException {

        if (username == null || password == null) {
            throw new IllegalArgumentException(
                "Invalid account information."
            );
        }

        username = username.trim();

        if (username.isEmpty() ||
            username.contains("|") ||
            username.contains("/") ||
            username.contains("\n") ||
            username.contains("\r") ||
            password.length == 0) {

            throw new IllegalArgumentException(
                "Invalid account information."
            );
        }

        Files.createDirectories(ACCOUNT_FILE.getParent());

        ArrayList<AccountRecord> accounts = readAccounts();

        // CHECK DUPLICATE USERNAME
        for (AccountRecord account : accounts) {

            if (account.username.equalsIgnoreCase(username)) {
                return false;
            }
        }

        // GENERATE RANDOM SALT
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        // HASH PASSWORD
        byte[] passwordHash = hashPassword(password, salt);

        // ADD NEW ACCOUNT
        accounts.add(
            new AccountRecord(username, salt, passwordHash)
        );

        // SORT ACCOUNTS ALPHABETICALLY
        insertionSortAccounts(accounts);

        // SAVE SORTED ACCOUNTS
        writeAccounts(accounts);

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

        ArrayList<AccountRecord> accounts = readAccounts();

        for (AccountRecord account : accounts) {

            if (account.username.equalsIgnoreCase(
                username.trim())) {

                byte[] enteredHash =
                    hashPassword(password, account.salt);

                return MessageDigest.isEqual(
                    account.passwordHash,
                    enteredHash
                );
            }
        }

        return false;
    }

    // READ ALL ACCOUNTS
    private static ArrayList<AccountRecord> readAccounts()
        throws IOException {

        ArrayList<AccountRecord> accounts =
            new ArrayList<>();

        if (!Files.exists(ACCOUNT_FILE)) {
            return accounts;
        }

        try (BufferedReader reader =
            Files.newBufferedReader(
                ACCOUNT_FILE, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    // NEW NUMBERED FORMAT
                    int marker = line.indexOf("). ");

                    if (marker >= 0) {

                        String[] parts = line.substring(marker + 3)
                            .split(" / ", -1);

                        if (parts.length == 3 &&
                            parts[1].startsWith("SALT:") &&
                            parts[2].startsWith("HASH:")) {

                            String username = parts[0];

                            byte[] salt =
                                Base64.getUrlDecoder().decode(
                                    parts[1].substring(5)
                                );

                            byte[] hash =
                                Base64.getUrlDecoder().decode(
                                    parts[2].substring(5)
                                );

                            accounts.add(
                                new AccountRecord(
                                    username, salt, hash
                                )
                            );
                        }
                    }

                    // OLD FORMAT SUPPORT
                    else {

                        String[] parts = line.split("\\|", -1);

                        if (parts.length == 3) {

                            accounts.add(
                                new AccountRecord(
                                    parts[0],
                                    fromHex(parts[1]),
                                    fromHex(parts[2])
                                )
                            );
                        }
                    }

                } catch (RuntimeException invalidLine) {

                    System.err.println(
                        "Skipping invalid account record."
                    );
                }
            }
        }

        return accounts;
    }

    // MANUAL INSERTION SORT BY USERNAME
    private static void insertionSortAccounts(
        ArrayList<AccountRecord> accounts) {

        for (int i = 1; i < accounts.size(); i++) {

            AccountRecord key = accounts.get(i);
            int j = i - 1;

            while (j >= 0 &&
                accounts.get(j).username.compareToIgnoreCase(
                    key.username
                ) > 0) {

                accounts.set(j + 1, accounts.get(j));
                j--;
            }

            accounts.set(j + 1, key);
        }
    }

    // SAVE NUMBERED ACCOUNTS
    private static void writeAccounts(
        ArrayList<AccountRecord> accounts)
        throws IOException {

        Files.createDirectories(ACCOUNT_FILE.getParent());

        try (BufferedWriter writer =
            Files.newBufferedWriter(
                ACCOUNT_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            writer.write("ADMIN ACCOUNTS");
            writer.newLine();
            writer.write("==========================================");
            writer.newLine();
            writer.newLine();

            for (int i = 0; i < accounts.size(); i++) {

                AccountRecord account = accounts.get(i);

                writer.write(
                    (i + 1) + "). " +
                    account.username +
                    " / SALT:" +
                    Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(account.salt) +
                    " / HASH:" +
                    Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(account.passwordHash)
                );

                writer.newLine();
            }

            writer.newLine();
            writer.write("==========================================");
            writer.newLine();

            writer.write(
                "TOTAL ACCOUNTS: " + accounts.size()
            );

            writer.newLine();
        }
    }

    // HASH PASSWORD USING PBKDF2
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

    // OLD HEX FORMAT SUPPORT
    private static byte[] fromHex(String hex) {

        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException(
                "Invalid hexadecimal data."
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
