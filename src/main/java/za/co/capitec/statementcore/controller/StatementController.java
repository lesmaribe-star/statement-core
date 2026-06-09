package za.co.capitec.statementcore.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import za.co.capitec.statementcore.model.ContextDto;
import za.co.capitec.statementcore.service.statement.StatementService;
import za.co.statement.core.api.StatementApi;
import za.co.statement.core.model.StatementRequest;
import za.co.statement.core.model.StatementResponse;

@RestController
@AllArgsConstructor
public class StatementController implements StatementApi {

    private final StatementService statementService;

    /**
     * POST /api/v1/statement/request : Generate customer statement for selected months and return a download link.
     * Generate customer statement.
     *
     * @param customerId Unique identifier of the customer requesting the statement. (required)
     * @param statementRequest  (required)
     * @return Successful response (status code 200)
     *         or Invalid request payload (status code 400)
     *         or Unauthorized - missing or invalid OAuth2 token (status code 401)
     *         or Forbidden - insufficient scope (status code 403)
     */
    @Override
    public ResponseEntity<StatementResponse> generateStatement(String customerId, StatementRequest statementRequest) {
        return new ResponseEntity<>(statementService.generateStatement(new ContextDto(customerId), statementRequest),
                HttpStatus.OK);
    }

    /**
     * GET /statement/{id}/download : Download a customer statement (PDF)
     * Provides a secure, time-limited download link for a customer statement. Requires a signed JWT token as query parameter. The token encodes the customerId, statementId, and expiry time. The endpoint validates the token, ensures the requesting principal matches the customerId, and streams the PDF.
     *
     * @param id Unique statement identifier (required)
     * @param token Signed JWT token containing statementId, customerId, and expiry (required)
     * @return PDF file successfully returned (status code 200)
     *         or Unauthorized - invalid or expired token (status code 401)
     *         or Forbidden - token does not match authenticated customer (status code 403)
     *         or Statement not found for this customer (status code 404)
     */
    @Override
    public ResponseEntity<Resource> downloadStatement(String id, String token) {
        final InputStreamResource resource = statementService.downloadStatement(id, token);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + id + ".pdf\"")
                .body(resource);
    }
}
