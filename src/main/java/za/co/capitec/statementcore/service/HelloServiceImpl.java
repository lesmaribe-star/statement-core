package za.co.capitec.statementcore.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import za.co.statement.core.model.HelloResponse;

@Slf4j
@Service
public class HelloServiceImpl implements HelloService {

    /**
     * This method is a placeholder for the actual implementation of the hello service.
     * It currently returns null, but in a real implementation, it would return a HelloResponse object
     * containing the appropriate response data.
     *
     * @return a HelloResponse object containing the response data for the hello service.
     */
    @Override
    public HelloResponse hello() {
        log.info("Hello service called");
        final HelloResponse helloResponse = new HelloResponse();
        helloResponse.setMessage("Hello World");
        return helloResponse;
    }
}
