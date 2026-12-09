package mx.edu.tecnm.fletes.operador;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class OperadorTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 8);

    @Test
    void licenciaQueVenceHoyTodaviaEsVigente() {
        assertThat(operadorConVigencia(HOY).licenciaVigente(HOY)).isTrue();
    }

    @Test
    void licenciaQueVencioAyerNoEsVigente() {
        assertThat(operadorConVigencia(HOY.minusDays(1)).licenciaVigente(HOY)).isFalse();
    }

    @Test
    void respuestaIndicaDiasParaVencer() {
        OperadorResponse respuesta = OperadorMapper.toResponse(operadorConVigencia(HOY.plusDays(15)), HOY);

        assertThat(respuesta.diasParaVencer()).isEqualTo(15);
        assertThat(respuesta.licenciaVigente()).isTrue();
    }

    private static Operador operadorConVigencia(LocalDate vigencia) {
        return new Operador("Operador de prueba", "LF000001", "E", vigencia, null);
    }
}
