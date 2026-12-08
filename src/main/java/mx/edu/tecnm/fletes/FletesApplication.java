package mx.edu.tecnm.fletes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FletesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FletesApplication.class, args);
    }
}
