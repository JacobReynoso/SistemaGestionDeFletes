package mx.edu.tecnm.fletes.reporte;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/reportes")
@PreAuthorize("hasAnyRole('ADMIN', 'CONTADOR')")
@Tag(name = "Reportes", description = "Servicios por periodo, ingresos por cliente y uso de unidades (RF-24)")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/servicios")
    @Operation(summary = "Servicios por estado cuya fecha de carga está en el periodo (por defecto, el mes en curso)")
    public ReporteServiciosResponse servicios(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.servicios(desde, hasta);
    }

    @GetMapping("/ingresos")
    @Operation(summary = "Ingresos por cliente: facturado, cobrado y pendiente de las facturas del periodo")
    public ReporteIngresosResponse ingresos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.ingresos(desde, hasta);
    }

    @GetMapping("/uso-unidades")
    @Operation(summary = "Uso de unidades: servicios realizados, kilómetros y horas en servicio en el periodo")
    public ReporteUsoUnidadesResponse usoUnidades(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.usoUnidades(desde, hasta);
    }
}
