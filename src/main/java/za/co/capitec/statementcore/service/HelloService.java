package za.co.capitec.statementcore.service;

import za.co.statement.core.model.HelloResponse;

public interface HelloService {

    /**
     * Method to return a greeting message.
     *
     * @return a HelloResponse containing the greeting message
     */
    HelloResponse hello();
}
