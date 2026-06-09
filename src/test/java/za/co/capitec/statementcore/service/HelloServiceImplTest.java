package za.co.capitec.statementcore.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.statement.core.model.HelloResponse;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class HelloServiceImplTest {

    private HelloServiceImpl helloService;

    @BeforeEach
    void setUp() {
        helloService = new HelloServiceImpl();
    }

    @Test
    void hello_shouldReturnHelloResponse() {
        HelloResponse response = helloService.hello();

        assertThat(response).isNotNull();
    }

    @Test
    void hello_shouldReturnHelloWorldMessage() {
        HelloResponse response = helloService.hello();

        assertThat(response.getMessage()).isEqualTo("Hello World");
    }

    @Test
    void hello_shouldReturnNonNullMessage() {
        HelloResponse response = helloService.hello();

        assertThat(response.getMessage()).isNotNull();
        assertThat(response.getMessage()).isNotEmpty();
    }
}
