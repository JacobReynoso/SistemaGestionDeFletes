package mx.edu.tecnm.fletes.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj de la aplicación. Las reglas que dependen de la fecha (vigencia de
 * licencias, tarifas, mantenimientos) lo usan en lugar de {@code LocalDate.now()}
 * para trabajar con la zona horaria de la empresa y poder probarse.
 */
@Configuration
public class TiempoConfig {

    @Bean
    public Clock clock(@Value("${app.zona-horaria}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }
}
