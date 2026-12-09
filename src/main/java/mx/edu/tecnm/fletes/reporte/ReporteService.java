package mx.edu.tecnm.fletes.reporte;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.cliente.Cliente;
import mx.edu.tecnm.fletes.common.SolicitudInvalidaException;
import mx.edu.tecnm.fletes.factura.EstadoFactura;
import mx.edu.tecnm.fletes.factura.Factura;
import mx.edu.tecnm.fletes.seguimiento.Seguimiento;
import mx.edu.tecnm.fletes.servicio.EstadoServicio;
import mx.edu.tecnm.fletes.servicio.ServicioFlete;
import mx.edu.tecnm.fletes.unidad.Unidad;

/**
 * Reportes (RF-24). El periodo [desde, hasta] es inclusivo; si no se indica, va
 * del primer día del mes en curso a hoy.
 */
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private static final List<EstadoServicio> REALIZADOS = List.of(EstadoServicio.ENTREGADO, EstadoServicio.FACTURADO);
    private static final BigDecimal SESENTA = BigDecimal.valueOf(60);

    private final ReporteRepository repository;
    private final Clock clock;

    public ReporteService(ReporteRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public ReporteServiciosResponse servicios(LocalDate desde, LocalDate hasta) {
        Periodo p = periodo(desde, hasta);
        Map<EstadoServicio, Long> porEstado = new EnumMap<>(EstadoServicio.class);
        for (EstadoServicio estado : EstadoServicio.values()) {
            porEstado.put(estado, 0L);
        }
        for (Object[] fila : repository.contarServiciosPorEstado(p.inicio(), p.fin())) {
            porEstado.put((EstadoServicio) fila[0], (Long) fila[1]);
        }
        long total = porEstado.values().stream().mapToLong(Long::longValue).sum();
        return new ReporteServiciosResponse(p.desde(), p.hasta(), total, porEstado);
    }

    public ReporteIngresosResponse ingresos(LocalDate desde, LocalDate hasta) {
        Periodo p = periodo(desde, hasta);
        Map<Cliente, List<Factura>> porCliente = repository.facturasDelPeriodo(p.inicio(), p.fin()).stream()
                .collect(Collectors.groupingBy(f -> f.getServicio().getCliente(), LinkedHashMap::new,
                        Collectors.toList()));
        List<IngresoClienteResponse> clientes = porCliente.entrySet().stream()
                .map(e -> ingresoDe(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(IngresoClienteResponse::total).reversed()
                        .thenComparing(IngresoClienteResponse::cliente))
                .toList();
        return new ReporteIngresosResponse(p.desde(), p.hasta(), clientes,
                sumar(clientes, IngresoClienteResponse::total),
                sumar(clientes, IngresoClienteResponse::cobrado),
                sumar(clientes, IngresoClienteResponse::pendiente));
    }

    public ReporteUsoUnidadesResponse usoUnidades(LocalDate desde, LocalDate hasta) {
        Periodo p = periodo(desde, hasta);
        List<ServicioFlete> realizados = repository.serviciosRealizados(REALIZADOS, p.inicio(), p.fin());
        Map<Long, LocalDateTime> salidas = realizados.isEmpty()
                ? Map.of()
                : repository.salidas(realizados.stream().map(ServicioFlete::getId).toList()).stream()
                        .collect(Collectors.toMap(s -> s.getServicio().getId(), Seguimiento::getFechaHora,
                                (a, b) -> a.isBefore(b) ? a : b));

        Map<Unidad, List<ServicioFlete>> porUnidad = realizados.stream()
                .collect(Collectors.groupingBy(ServicioFlete::getUnidad, LinkedHashMap::new, Collectors.toList()));
        List<UsoUnidadResponse> unidades = porUnidad.entrySet().stream()
                .map(e -> usoDe(e.getKey(), e.getValue(), salidas))
                .sorted(Comparator.comparingLong(UsoUnidadResponse::servicios).reversed()
                        .thenComparing(UsoUnidadResponse::kilometros, Comparator.reverseOrder())
                        .thenComparing(UsoUnidadResponse::numEconomico))
                .toList();
        return new ReporteUsoUnidadesResponse(p.desde(), p.hasta(), unidades);
    }

    private IngresoClienteResponse ingresoDe(Cliente cliente, List<Factura> facturas) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal cobrado = BigDecimal.ZERO;
        for (Factura f : facturas) {
            subtotal = subtotal.add(f.getSubtotal());
            iva = iva.add(f.getIva());
            total = total.add(f.getTotal());
            if (f.getEstado() == EstadoFactura.PAGADA) {
                cobrado = cobrado.add(f.getTotal());
            }
        }
        return new IngresoClienteResponse(cliente.getId(), cliente.getRazonSocial(), cliente.getRfc(),
                facturas.size(), subtotal, iva, total, cobrado, total.subtract(cobrado));
    }

    private UsoUnidadResponse usoDe(Unidad unidad, List<ServicioFlete> servicios, Map<Long, LocalDateTime> salidas) {
        BigDecimal kilometros = BigDecimal.ZERO;
        long minutos = 0;
        for (ServicioFlete s : servicios) {
            kilometros = kilometros.add(s.getCotizacion().getDistanciaKm());
            LocalDateTime salida = salidas.get(s.getId());
            if (salida != null && s.getFechaEntregaReal() != null && s.getFechaEntregaReal().isAfter(salida)) {
                minutos += Duration.between(salida, s.getFechaEntregaReal()).toMinutes();
            }
        }
        BigDecimal horas = BigDecimal.valueOf(minutos).divide(SESENTA, 2, RoundingMode.HALF_UP);
        return new UsoUnidadResponse(unidad.getId(), unidad.getNumEconomico(), unidad.getTipo(), servicios.size(),
                kilometros, horas);
    }

    private static BigDecimal sumar(List<IngresoClienteResponse> filas, Function<IngresoClienteResponse, BigDecimal> campo) {
        return filas.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Periodo periodo(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now(clock);
        LocalDate d = desde == null ? hoy.withDayOfMonth(1) : desde;
        LocalDate h = hasta == null ? hoy : hasta;
        if (h.isBefore(d)) {
            throw new SolicitudInvalidaException("La fecha hasta no puede ser anterior a la fecha desde");
        }
        return new Periodo(d, h, d.atStartOfDay(), h.plusDays(1).atStartOfDay());
    }

    /** Periodo inclusivo por días, expresado como intervalo [inicio, fin) de fecha y hora. */
    private record Periodo(LocalDate desde, LocalDate hasta, LocalDateTime inicio, LocalDateTime fin) {
    }
}
