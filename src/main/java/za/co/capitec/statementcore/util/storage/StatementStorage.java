package za.co.capitec.statementcore.util.storage;

import java.nio.file.Path;

public interface StatementStorage {

    /**
     * Stores the PDF bytes of a statement with the given statement ID.
     *
     * @param statementId the unique identifier for the statement
     * @param pdfBytes the byte array representing the PDF content of the statement
     */
    Path store(String statementId, byte[] pdfBytes);

    /**
     * Loads the PDF bytes of a statement with the given statement ID.
     *
     * @param statementId the unique identifier for the statement
     * @return a byte array representing the PDF content of the statement, or null if not found
     */
    byte[] load(String statementId);
}
