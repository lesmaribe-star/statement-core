package za.co.capitec.statementcore.service.statement;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import za.co.capitec.statementcore.client.TransactionsClient;
import za.co.capitec.statementcore.mapper.StatementMapper;
import za.co.capitec.statementcore.model.ContextDto;
import za.co.capitec.statementcore.model.StatementDeliveryMethod;
import za.co.capitec.statementcore.model.StatementStatus;
import za.co.capitec.statementcore.model.data.StatementEntity;
import za.co.capitec.statementcore.model.mapper.StatementResultDto;
import za.co.capitec.statementcore.repository.StatementRepository;
import za.co.capitec.statementcore.util.pdf.StatementGenerator;
import za.co.capitec.statementcore.util.storage.StatementStorage;
import za.co.capitec.transactions.client.model.TransactionsResponse;
import za.co.statement.core.model.StatementRequest;
import za.co.statement.core.model.StatementResponse;

import javax.crypto.SecretKey;

@Slf4j
@Service
@AllArgsConstructor
public class StatementServiceImpl implements StatementService {

    private static final int MAX_RANGE_MONTHS = 6;

    private final SecretKey jwtSecretKey;
    private final TransactionsClient transactionsClient;
    private final StatementGenerator statementGenerator;
    private final StatementStorage statementStorage;
    private final StatementMapper statementMapper;
    private final StatementRepository statementRepository;

    /**
     * Generate a statement based on the provided request.
     *
     * @param contextDto the context containing information about the customer for whom the statement is being generated
     * @param request the request containing the date selection to generate the statement
     * @return a response containing the link to download the generated statement
     */
    @Override
    public StatementResponse generateStatement(ContextDto contextDto, StatementRequest request) {
        if (StatementDeliveryMethod.ONLINE != StatementDeliveryMethod.fromApiEnum(request.getDeliveryMethod())) {
            throw new UnsupportedOperationException("Only ONLINE delivery method is currently supported");
        }

        // For fraud prevention, we only look up statements for this customer
        final Optional<StatementEntity> existing = statementRepository.findByCustomerIdAndFromDateAndToDate(
                contextDto.customerId(),
                request.getFromDate(),
                request.getToDate()
        );

        if (existing.isPresent()) {
            // Criterial already exists, therefore return new link without regenerating statement
            // This also means multiple links can be generated for the same statement,
            // but they will all point to the same file and have the same expiry time
            StatementEntity entity = existing.get();
            return statementMapper.toResponse(new StatementResultDto(
                    entity.getStatementId(),
                    getStatementDownloadLink(contextDto.customerId(), entity.getStatementId()),
                    LocalDateTime.now().plusMinutes(15)//todo must be configurable
            ));
        }

        final TransactionsResponse transactions = transactionsClient.getTransactions(request.getFromDate(),
                request.getToDate(), contextDto.customerId());
        final byte[] pdfBytes = statementGenerator.generate(contextDto, request, transactions.getTransactions());
        final String statementId = UUID.randomUUID().toString();

        // Store the PDF file
        final Path storagePath = statementStorage.store(statementId, pdfBytes);

        // Persist metadata in DB
        final StatementEntity entity = StatementEntity.builder()
                .statementId(statementId)
                .customerId(contextDto.customerId())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .storagePath(storagePath.toString())
                .fileSizeBytes(pdfBytes.length)
                .status(StatementStatus.GENERATED)
                .createdAt(LocalDateTime.now())
                .build();

        statementRepository.save(entity);

        return statementMapper.toResponse(new StatementResultDto(
                statementId,
                getStatementDownloadLink(contextDto.customerId(), statementId),
                LocalDateTime.now().plusMinutes(15) //todo must be configurable
        ));
    }

    /**
     * Download the generated statement using the provided ID and token.
     *
     * @param id the unique identifier of the statement to be downloaded
     * @param token the authentication token required to access the statement
     * @return an InputStreamResource containing the statement data for download
     */
    @Override
    public InputStreamResource downloadStatement(String id, String token) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();

        final String customerId = claims.getSubject();
        final String statementId = claims.get("statementId", String.class);

        if (!id.equals(statementId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token does not match statement ID");
        }

        // Ensure statement exists for this customer
        final StatementEntity entity = statementRepository.findByStatementId(statementId)
                .filter(e -> e.getCustomerId().equals(customerId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Statement not found"));

        try {
            // Load decrypted bytes from storage
            byte[] decryptedBytes = statementStorage.load(entity.getStatementId());

            entity.setStatus(StatementStatus.DOWNLOADED);
            statementRepository.save(entity);

            return new InputStreamResource(new ByteArrayInputStream(decryptedBytes));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read statement file", e);
        }
    }

    private URI getStatementDownloadLink(String customerId, String statementId) {
        final Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);

        final String token = Jwts.builder()
                .setSubject(customerId)
                .claim("statementId", statementId)
                .setExpiration(Date.from(expiry))
                .signWith(jwtSecretKey, SignatureAlgorithm.HS256)
                .compact();

        return URI.create("http://localhost:8080/statement-core/statement/"
                + statementId + "/download?token=" + token);
    }
}
