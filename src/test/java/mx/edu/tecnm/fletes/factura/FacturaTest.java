package mx.edu.tecnm.fletes.factura;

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
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.servicio.ServicioFlete;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

class FacturaTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 8, 12, 0);

    @Test
    void ivaEsDieciseisPorCientoRedondeadoACentavos() {
        // 2,500 + 33.33 × 101 = 5,866.33 → IVA 938.6128 → 938.61
        Factura factura = new Factura("UUID", servicio("33.33", "101"), AHORA);

        assertThat(factura.getSubtotal()).isEqualByComparingTo("5866.33");
        assertThat(factura.getIva()).isEqualByComparingTo("938.61");
        assertThat(factura.getTotal()).isEqualByComparingTo("6804.94");
    }

    @Test
    void unaFacturaPagadaNoSeVuelveAPagar() {
        Factura factura = new Factura("UUID", servicio("20", "140"), AHORA);
        factura.registrarPago(FormaPago.EFECTIVO, AHORA, null);

        assertThat(factura.getEstado()).isEqualTo(EstadoFactura.PAGADA);
        assertThatThrownBy(() -> factura.registrarPago(FormaPago.EFECTIVO, AHORA, null))
                .isInstanceOf(ReglaNegocioException.class);
    }

    private ServicioFlete servicio(String precioPorKm, String distanciaKm) {
        Cliente cliente = new Cliente("Cliente", "CLI850101AB1", null, null, null, TipoCliente.EMPRESA);
        Ruta ruta = new Ruta("A", "B", new BigDecimal(distanciaKm), new BigDecimal("2"));
        Tarifa tarifa = new Tarifa(ruta, TipoUnidad.TORTON, new BigDecimal(precioPorKm), new BigDecimal("2500"),
                LocalDate.of(2026, 1, 1));
        Cotizacion cotizacion = new Cotizacion("COT-2026-001", cliente, ruta, tarifa, TipoCarga.GENERAL,
                new BigDecimal("1000"), AHORA);
        return new ServicioFlete("FL-2026-001", cotizacion, AHORA.plusDays(1), AHORA.plusDays(1).plusHours(2));
    }
}
