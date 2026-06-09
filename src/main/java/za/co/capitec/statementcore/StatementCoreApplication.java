package za.co.capitec.statementcore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class StatementCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(StatementCoreApplication.class, args);
    }

}
