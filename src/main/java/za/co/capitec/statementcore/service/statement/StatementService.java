package za.co.capitec.statementcore.service.statement;

import org.springframework.core.io.InputStreamResource;
import za.co.capitec.statementcore.model.ContextDto;
import za.co.statement.core.model.StatementRequest;
import za.co.statement.core.model.StatementResponse;

public interface StatementService {

    /**
     * Generate a statement based on the provided request.
     *
     * @param contextDto the context containing information about the customer for whom the statement is being generated
     * @param request the request containing the date selection to generate the statement
     * @return a response containing the link to download the generated statement
     */
    StatementResponse generateStatement(ContextDto contextDto, StatementRequest request);

    /**
     * Download the generated statement using the provided ID and token.
     *
     * @param id the unique identifier of the statement to be downloaded
     * @param token the authentication token required to access the statement
     * @return an InputStreamResource containing the statement data for download
     */
    InputStreamResource downloadStatement(String id, String token);
}
