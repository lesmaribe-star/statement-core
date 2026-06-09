package za.co.capitec.statementcore.client;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import za.co.capitec.transactions.client.model.TransactionsResponse;

@Component
@RequiredArgsConstructor
public class TransactionsClient {

    private final @Qualifier("transactionsRestClient") RestClient restClient;

    public TransactionsResponse getTransactions(LocalDate fromDate,
                                                LocalDate toDate,
                                                String customerId) {
        return restClient.get()
                .uri(uri -> uri.path("/transactions")
                        .queryParam("fromDate", fromDate)
                        .queryParam("toDate", toDate)
                        .queryParam("customerId", customerId)
                        .build())
                .retrieve()
                .body(TransactionsResponse.class);
    }
}
