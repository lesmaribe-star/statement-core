package za.co.capitec.statementcore.util.pdf;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import za.co.capitec.statementcore.model.ContextDto;
import za.co.capitec.transactions.client.model.Transaction;
import za.co.statement.core.model.StatementRequest;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class StatementGenerator {

    private final TemplateEngine templateEngine;

    /**
     * Generates a PDF statement based on the provided context, statement request, and transactions.
     *
     * @param contextDto the context containing customer information
     * @param statementRequest the request containing statement parameters
     * @param transactions the transactions to be included in the statement
     * @return a byte array representing the generated PDF statement
     */
    public byte[] generate(ContextDto contextDto, StatementRequest statementRequest, List<Transaction> transactions) {
        final Context context = new Context();
        context.setVariable("customerId", contextDto.customerId());
        context.setVariable("fromDate", statementRequest.getFromDate());
        context.setVariable("toDate", statementRequest.getToDate());
        context.setVariable("generatedAt", LocalDateTime.now());
        context.setVariable("transactions", transactions);

        final String html = templateEngine.process("pdf/statement", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            final PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (IOException ioEx) {
            log.error("Failed to render statement PDF for customer {}", contextDto.customerId(), ioEx);
            // TODO replace with a custom exception
            throw new IllegalStateException("Failed to render statement PDF", ioEx);
        }
    }
}
