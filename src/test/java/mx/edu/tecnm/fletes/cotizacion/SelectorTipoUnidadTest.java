package mx.edu.tecnm.fletes.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.tarifa.TarifaService;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.UnidadService;

@ExtendWith(MockitoExtension.class)
class SelectorTipoUnidadTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 8);
    private static final BigDecimal PESO = new BigDecimal("8500");

    @Mock
    private UnidadService unidadService;

    @Mock
    private TarifaService tarifaService;

    @InjectMocks
    private SelectorTipoUnidad selector;

    private final Ruta ruta = new Ruta("Ciudad Guzmán", "Guadalajara", new BigDecimal("140"), new BigDecimal("2.5"));

    @Test
    void eligeElTipoMasPequenoConCapacidadYTarifa() {
        // Hay rabones de 8.5 t pero sin tarifa en la ruta; el torton sí tiene tarifa
        lenient().when(unidadService.hayCapacidad(any(), eq(PESO))).thenReturn(false);
        when(unidadService.hayCapacidad(TipoUnidad.RABON, PESO)).thenReturn(true);
        when(unidadService.hayCapacidad(TipoUnidad.TORTON, PESO)).thenReturn(true);
        when(tarifaService.buscarVigenteOpcional(1L, TipoUnidad.RABON, HOY)).thenReturn(Optional.empty());
        Tarifa torton = tarifa(TipoUnidad.TORTON);
        when(tarifaService.buscarVigenteOpcional(1L, TipoUnidad.TORTON, HOY)).thenReturn(Optional.of(torton));

        assertThat(selector.seleccionar(1L, null, PESO, HOY)).isSameAs(torton);
    }

    @Test
    void sinNingunTipoDisponibleLanzaReglaNegocio() {
        when(unidadService.hayCapacidad(any(), eq(PESO))).thenReturn(false);

        assertThatThrownBy(() -> selector.seleccionar(1L, null, PESO, HOY))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void tipoSolicitadoSinCapacidadLanzaReglaNegocio() {
        when(unidadService.hayCapacidad(TipoUnidad.PICKUP, PESO)).thenReturn(false);

        assertThatThrownBy(() -> selector.seleccionar(1L, TipoUnidad.PICKUP, PESO, HOY))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("PICKUP");
    }

    @Test
    void elMontoEsPrecioBaseMasPrecioPorKilometro() {
        Tarifa torton = tarifa(TipoUnidad.TORTON);

        assertThat(torton.calcular(ruta.getDistanciaKm())).isEqualByComparingTo("4250.00");
    }

    private Tarifa tarifa(TipoUnidad tipo) {
        return new Tarifa(ruta, tipo, new BigDecimal("20.00"), new BigDecimal("1450.00"), HOY.minusDays(1));
    }
}
