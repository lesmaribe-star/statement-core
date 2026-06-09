package za.co.capitec.statementcore.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import za.co.capitec.statementcore.client.TransactionsClient;
import za.co.capitec.statementcore.mapper.StatementMapper;
import za.co.capitec.statementcore.model.ContextDto;
import za.co.capitec.statementcore.model.StatementStatus;
import za.co.capitec.statementcore.model.data.StatementEntity;
import za.co.capitec.statementcore.repository.StatementRepository;
import za.co.capitec.statementcore.service.statement.StatementServiceImpl;
import za.co.capitec.statementcore.util.pdf.StatementGenerator;
import za.co.capitec.statementcore.util.storage.StatementStorage;
import za.co.capitec.transactions.client.model.TransactionsResponse;
import za.co.statement.core.model.StatementRequest;
import za.co.statement.core.model.StatementResponse;

import javax.crypto.SecretKey;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StatementServiceImplTest {

    private SecretKey secretKey;
    private TransactionsClient transactionsClient;
    private StatementGenerator statementGenerator;
    private StatementStorage statementStorage;
    private StatementMapper statementMapper;
    private StatementRepository statementRepository;

    private StatementServiceImpl service;

    @BeforeEach
    void setUp() {
        secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        transactionsClient = mock(TransactionsClient.class);
        statementGenerator = mock(StatementGenerator.class);
        statementStorage = mock(StatementStorage.class);
        statementMapper = mock(StatementMapper.class);
        statementRepository = mock(StatementRepository.class);

        service = new StatementServiceImpl(secretKey, transactionsClient,
                statementGenerator, statementStorage, statementMapper, statementRepository);
    }

    @Test
    void generateStatement_existingStatement_returnsExistingLink() {
        ContextDto context = new ContextDto("ABC-0001");
        StatementRequest request = new StatementRequest(LocalDate.now(), LocalDate.now().plusDays(1), StatementRequest.DeliveryMethodEnum.ONLINE);

        StatementEntity existing = StatementEntity.builder()
                .statementId("existing-id")
                .customerId("ABC-0001")
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .storagePath("path/to/file.pdf")
                .status(StatementStatus.GENERATED)
                .build();

        when(statementRepository.findByCustomerIdAndFromDateAndToDate("ABC-0001", request.getFromDate(), request.getToDate()))
                .thenReturn(Optional.of(existing));
        when(statementMapper.toResponse(any())).thenReturn(new StatementResponse());

        StatementResponse response = service.generateStatement(context, request);

        assertNotNull(response);
        verify(statementRepository, never()).save(any());
        verify(statementGenerator, never()).generate(any(), any(), any());
    }

    @Test
    void generateStatement_newStatement_savesAndReturnsLink() throws Exception {
        ContextDto context = new ContextDto("ABC-0001");
        StatementRequest request = new StatementRequest(LocalDate.now(), LocalDate.now().plusDays(1), StatementRequest.DeliveryMethodEnum.ONLINE);

        when(statementRepository.findByCustomerIdAndFromDateAndToDate(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(transactionsClient.getTransactions(any(), any(), any()))
                .thenReturn(new TransactionsResponse());
        when(statementGenerator.generate(any(), any(), any())).thenReturn("PDF".getBytes());
        Path tempFile = Files.createTempFile("statement", ".pdf");
        when(statementStorage.store(any(), any())).thenReturn(tempFile);
        when(statementMapper.toResponse(any())).thenReturn(new StatementResponse());

        StatementResponse response = service.generateStatement(context, request);

        assertNotNull(response);
        verify(statementRepository).save(any(StatementEntity.class));
    }

    @Test
    void downloadStatement_validToken_returnsResource() throws Exception {
        StatementEntity entity = StatementEntity.builder()
                .statementId("stmt-123")
                .customerId("ABC-0001")
                .storagePath("blablabla.pdf.enc")
                .build();

        when(statementRepository.findByStatementId("stmt-123"))
                .thenReturn(Optional.of(entity));

        byte[] decryptedPdf = "dummy-pdf-content".getBytes();
        when(statementStorage.load("stmt-123")).thenReturn(decryptedPdf);

        String token = Jwts.builder()
                .setSubject("ABC-0001")
                .claim("statementId", "stmt-123")
                .signWith(secretKey)
                .compact();

        InputStreamResource resource = service.downloadStatement("stmt-123", token);

        assertNotNull(resource);
        verify(statementRepository).save(entity);
        assertEquals(StatementStatus.DOWNLOADED, entity.getStatus());

        byte[] actual = resource.getInputStream().readAllBytes();
        assertArrayEquals(decryptedPdf, actual);
    }

    @Test
    void downloadStatement_invalidId_throwsForbidden() {
        String token = Jwts.builder()
                .setSubject("ABC-0001")
                .claim("statementId", "stmt-123")
                .signWith(secretKey)
                .compact();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.downloadStatement("wrong-id", token));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void downloadStatement_notFound_throwsNotFound() {
        when(statementRepository.findByStatementId("stmt-123")).thenReturn(Optional.empty());

        String token = Jwts.builder()
                .setSubject("ABC-0001")
                .claim("statementId", "stmt-123")
                .signWith(secretKey)
                .compact();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.downloadStatement("stmt-123", token));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
