package za.co.capitec.statementcore.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import za.co.statement.core.api.HelloApi;
import za.co.statement.core.model.HelloResponse;
import za.co.capitec.statementcore.service.HelloService;

@RestController
@AllArgsConstructor
public class HelloController implements HelloApi {

    private final HelloService helloService;

    /**
     * Endpoint to retrieve a greeting message.
     *
     * @return a ResponseEntity containing the HelloResponse with the greeting message.
     */
    @Override
    public ResponseEntity<HelloResponse> getHello() {
        return new ResponseEntity<>(helloService.hello(), HttpStatus.OK);
    }
}
