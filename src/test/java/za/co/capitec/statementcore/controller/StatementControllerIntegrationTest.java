package za.co.capitec.statementcore.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StatementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestStatement_shouldReturnDownloadLink() throws Exception {
        String requestBody = """
            {
              "fromDate": "2026-03-01",
              "toDate": "2026-05-31",
              "deliveryMethod": "ONLINE"
            }
            """;

        mockMvc.perform(post("/statement/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("customerId", "ABC-0001")
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statementId").exists())
                .andExpect(jsonPath("$.downloadUrl").exists())
                .andExpect(jsonPath("$.expiresAt").exists());
    }
}
