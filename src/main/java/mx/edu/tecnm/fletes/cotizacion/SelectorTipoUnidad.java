package mx.edu.tecnm.fletes.cotizacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.tarifa.TarifaService;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.UnidadService;

/**
 * Elige la tarifa con la que se cotiza. Si la solicitud indica el tipo de unidad
 * se usa ese; si no, se elige el tipo más pequeño que tenga, a la vez, alguna
 * unidad activa con capacidad para el peso y tarifa vigente en la ruta.
 */
@Component
public class SelectorTipoUnidad {

    /** Tipos de unidad de menor a mayor tamaño. */
    static final List<TipoUnidad> DE_MENOR_A_MAYOR = List.of(TipoUnidad.PICKUP, TipoUnidad.RABON,
            TipoUnidad.TORTON, TipoUnidad.TRACTOCAMION);

    private final UnidadService unidadService;
    private final TarifaService tarifaService;

    public SelectorTipoUnidad(UnidadService unidadService, TarifaService tarifaService) {
        this.unidadService = unidadService;
        this.tarifaService = tarifaService;
    }

    public Tarifa seleccionar(Long rutaId, TipoUnidad solicitado, BigDecimal pesoKg, LocalDate fecha) {
        if (solicitado != null) {
            if (!unidadService.hayCapacidad(solicitado, pesoKg)) {
                throw new ReglaNegocioException("La flota no tiene unidades " + solicitado + " con capacidad para "
                        + pesoKg.toPlainString() + " kg");
            }
            return tarifaService.buscarVigenteOpcional(rutaId, solicitado, fecha)
                    .orElseThrow(() -> new ReglaNegocioException("No hay tarifa vigente para unidades " + solicitado
                            + " en la ruta solicitada"));
        }
        return DE_MENOR_A_MAYOR.stream()
                .filter(tipo -> unidadService.hayCapacidad(tipo, pesoKg))
                .map(tipo -> tarifaService.buscarVigenteOpcional(rutaId, tipo, fecha))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("Ningún tipo de unidad con capacidad para "
                        + pesoKg.toPlainString() + " kg tiene tarifa vigente en la ruta solicitada"));
    }
}
