package mx.edu.tecnm.fletes.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import mx.edu.tecnm.fletes.cliente.Cliente;
import mx.edu.tecnm.fletes.cliente.TipoCliente;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.cotizacion.TipoCarga;
import mx.edu.tecnm.fletes.operador.Operador;
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;

/**
 * Transiciones del diagrama de estados (figura 6) implementadas en la entidad.
 */
class ServicioFleteTest {

    private static final LocalDateTime CARGA = LocalDateTime.of(2026, 12, 18, 8, 0);

    private final Unidad unidad = new Unidad("T-07", "JAL7777", "International", "MV607", 2021, TipoUnidad.TORTON,
            new BigDecimal("12000"));
    private final Operador operador = new Operador("Ramón Ortiz", "LF123456", "C", LocalDate.of(2027, 6, 30), null);

    @Test
    void cicloCompletoHastaEntregado() {
        ServicioFlete s = nuevo();
        s.asignar(unidad, operador);
        s.iniciarViaje();
        s.registrarIncidencia();
        s.reanudar();
        s.confirmarEntrega(CARGA.plusHours(3), "Andrea López", null, null);

        assertThat(s.getEstado()).isEqualTo(EstadoServicio.ENTREGADO);
        assertThat(s.getRecibidoPor()).isEqualTo("Andrea López");
    }

    @Test
    void noSeIniciaUnViajeSinAsignar() {
        assertThatThrownBy(nuevo()::iniciarViaje).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noSeEntregaDuranteUnaIncidencia() {
        ServicioFlete s = nuevo();
        s.asignar(unidad, operador);
        s.iniciarViaje();
        s.registrarIncidencia();

        assertThatThrownBy(() -> s.confirmarEntrega(CARGA, "x", null, null)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noSeReasignaUnaVezEnTransito() {
        ServicioFlete s = nuevo();
        s.asignar(unidad, operador);
        s.iniciarViaje();

        assertThatThrownBy(() -> s.asignar(unidad, operador)).isInstanceOf(ReglaNegocioException.class);
    }

    private ServicioFlete nuevo() {
        Cliente cliente = new Cliente("Agrícola Zapotlán", "AZA850101AB1", null, null, null, TipoCliente.EMPRESA);
        Ruta ruta = new Ruta("Ciudad Guzmán", "Colima", new BigDecimal("140"), new BigDecimal("2.5"));
        Tarifa tarifa = new Tarifa(ruta, TipoUnidad.TORTON, new BigDecimal("20"), new BigDecimal("1450"),
                LocalDate.of(2026, 1, 1));
        Cotizacion cotizacion = new Cotizacion("COT-2026-001", cliente, ruta, tarifa, TipoCarga.AGRICOLA,
                new BigDecimal("8500"), CARGA.minusDays(2));
        return new ServicioFlete("FL-2026-001", cotizacion, CARGA, CARGA.plusMinutes(150));
    }
}
