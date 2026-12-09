package mx.edu.tecnm.fletes.mantenimiento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;

class MantenimientoTest {

    private final Unidad unidad = new Unidad("T-01", "JAL1234", "Kenworth", "T680", 2021, TipoUnidad.TRACTOCAMION,
            new BigDecimal("30000"));

    @Test
    void cicloNormalProgramadoEnProcesoCompletado() {
        Mantenimiento m = nuevo();
        m.iniciar();
        m.completar(150000, new BigDecimal("5400.00"));

        assertThat(m.getEstado()).isEqualTo(EstadoMantenimiento.COMPLETADO);
        assertThat(m.getKilometraje()).isEqualTo(150000);
    }

    @Test
    void noSePuedeIniciarDosVeces() {
        Mantenimiento m = nuevo();
        m.iniciar();

        assertThatThrownBy(m::iniciar).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void unMantenimientoCanceladoNoSeCompleta() {
        Mantenimiento m = nuevo();
        m.cancelar();

        assertThatThrownBy(() -> m.completar(1, BigDecimal.ONE)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void soloSeReprogramaEnEstadoProgramado() {
        Mantenimiento m = nuevo();
        m.iniciar();

        assertThatThrownBy(() -> m.reprogramar(TipoMantenimiento.CORRECTIVO, "x", LocalDate.now(), null, null))
                .isInstanceOf(ReglaNegocioException.class);
    }

    private Mantenimiento nuevo() {
        return new Mantenimiento(unidad, TipoMantenimiento.PREVENTIVO, "Servicio de 50,000 km",
                LocalDate.of(2026, 12, 15), null, null);
    }
}
