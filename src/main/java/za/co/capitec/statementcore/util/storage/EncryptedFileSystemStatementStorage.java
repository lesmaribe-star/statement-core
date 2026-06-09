package za.co.capitec.statementcore.util.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;

@Slf4j
@Component
public class EncryptedFileSystemStatementStorage implements StatementStorage {

    private final Path baseDir;
    private final SecretKey aesKey;

    public EncryptedFileSystemStatementStorage(@Value("${statements.storage-dir:./statements}") String dir,
            SecretKey aesKey) throws IOException {
        this.baseDir = Paths.get(dir);
        this.aesKey = aesKey;
        Files.createDirectories(baseDir);
    }

    /**
     * Stores the PDF bytes of a statement with the given statement ID.
     *
     * @param statementId the unique identifier for the statement
     * @param pdfBytes the byte array representing the PDF content of the statement
     */
    @Override
    public Path store(String statementId, byte[] pdfBytes) {
        try {
            Path target = baseDir.resolve(statementId + ".pdf.enc");

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);

            cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(pdfBytes);

            // Store IV + ciphertext together
            byte[] output = ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv)
                    .put(encrypted)
                    .array();

            Files.write(target, output);
            return target;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encrypt and store statement " + statementId, e);
        }
    }

    /**
     * Loads the PDF bytes of a statement with the given statement ID.
     *
     * @param statementId the unique identifier for the statement
     * @return a byte array representing the PDF content of the statement, or null if not found
     */
    @Override
    public byte[] load(String statementId) {
        try {
            Path target = baseDir.resolve(statementId + ".pdf.enc");
            byte[] fileBytes = Files.readAllBytes(target);

            ByteBuffer buffer = ByteBuffer.wrap(fileBytes);
            byte[] iv = new byte[12];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(128, iv));
            return cipher.doFinal(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to decrypt statement " + statementId, e);
        }
    }
}
